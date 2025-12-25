package capstone.core.service.impl;

import capstone.controller.credentials.CreateEvaluationRequest;
import capstone.controller.credentials.CreateEvaluationResponse;
import capstone.controller.credentials.ManualGroupRequest;
import capstone.controller.credentials.StudentGroupDTO;
import capstone.core.entity.gitlab.GitLabGroup;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.entity.studentgroup.GroupCreationMode;
import capstone.core.entity.studentgroup.StudentGroup;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.Users;
import capstone.core.service.GitLabApiService;
import capstone.core.service.ProjectEvaluationService;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.data.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
@Slf4j
public class ProjectEvaluationServiceImpl implements ProjectEvaluationService {

    private final LabEvaluationRepository labEvaluationRepository;
    private final TeachingUnitRepository teachingUnitRepository;
    private final UsersRepository usersRepository;
    private final StudentGroupRepository studentGroupRepository;
    private final GitLabGroupRepository gitLabGroupRepository;
    private final GitProjectRepository gitProjectRepository;
    private final GitLabApiService gitLabApiService;

    public ProjectEvaluationServiceImpl(
            LabEvaluationRepository labEvaluationRepository,
            TeachingUnitRepository teachingUnitRepository,
            UsersRepository usersRepository,
            StudentGroupRepository studentGroupRepository,
            GitLabGroupRepository gitLabGroupRepository,
            GitProjectRepository gitProjectRepository,
            GitLabApiService gitLabApiService) {

        this.labEvaluationRepository = labEvaluationRepository;
        this.teachingUnitRepository = teachingUnitRepository;
        this.usersRepository = usersRepository;
        this.studentGroupRepository = studentGroupRepository;
        this.gitLabGroupRepository = gitLabGroupRepository;
        this.gitProjectRepository = gitProjectRepository;
        this.gitLabApiService = gitLabApiService;
    }

    @Override
    @Transactional
    public CreateEvaluationResponse createEvaluationWithGroups(CreateEvaluationRequest request, String teacherUsername)
            throws Exception {

        log.info("🔧 Creating evaluation '{}' for teacher '{}'", request.getName(), teacherUsername);

        // -----------------------------------------------------
        // 1. VALIDATE TEACHER
        // -----------------------------------------------------

        Users user = usersRepository.findByUsername(teacherUsername);
        if (user == null)
            throw new UserNotFoundException("Teacher not found: " + teacherUsername);
        if (!(user instanceof Teacher))
            throw new IllegalArgumentException("User is not a teacher: " + teacherUsername);

        Teacher teacher = (Teacher) user;

        // -----------------------------------------------------
        // 1B. DETERMINE WHICH TOKEN TO USE
        // -----------------------------------------------------

        String gitlabToken;

        if (request.getGitlabToken() != null && !request.getGitlabToken().isEmpty()) {
            gitlabToken = request.getGitlabToken();
            log.info("🔐 Using GitLab token provided by CREATE PROJECT page");
        } else {
            gitlabToken = teacher.getGitlabToken();
            log.info("🔐 Using teacher's stored GitLab token (fallback)");
        }

        if (gitlabToken == null || gitlabToken.isEmpty()) {
            throw new IllegalArgumentException("No GitLab token available (front or profile)");
        }

        // -----------------------------------------------------
        // 2. VALIDATE TEACHING UNIT
        // -----------------------------------------------------

        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(request.getTeachingUnitCode());
        if (teachingUnit == null)
            throw new TeachingUnitNotFoundException("Teaching unit not found: " + request.getTeachingUnitCode());

        List<Student> students = teachingUnit.getUsers().stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .collect(Collectors.toList());

        // Allow creating evaluations without students (teacher can add students later)
        if (students.isEmpty()) {
            log.warn("No students found in teaching unit: {}. Creating evaluation without groups.",
                    request.getTeachingUnitCode());
        }

        LabEvaluation labEvaluation = new LabEvaluation();
        labEvaluation.setName(request.getName());
        labEvaluation.setStartDate(request.getStartDate());
        labEvaluation.setEndDate(request.getEndDate());
        labEvaluation.setGroupCreationMode(request.getGroupCreationMode());
        labEvaluation.setGroupSize(request.getGroupSize());
        labEvaluation.setTeachingUnit(teachingUnit);

        if (request.getReferenceProjectId() != null) {
            Integer targetId = request.getReferenceProjectId().intValue();
            GitProject ref = null;

            // 1. PRIORITY: Try to find by GitLab ID (what user expects)
            ref = gitProjectRepository.findByGitProjectId(targetId);
            log.info("🔍 Searching for reference project by GitLab ID: " + targetId);

            // 2. FALLBACK: Try to find by DB ID (legacy behavior)
            if (ref == null) {
                log.info("🔍 Not found by GitLab ID, trying Database ID: " + targetId);
                ref = gitProjectRepository.findById(request.getReferenceProjectId());
            }

            // 3. LAST RESORT: Fetch from GitLab if not found locally
            if (ref == null) {
                try {
                    log.info(" Not found locally. Fetching from GitLab ID: " + targetId);
                    GitProject gitlabProject = gitLabApiService.getProject(request.getReferenceProjectId(),
                            gitlabToken);

                    ref = new GitProject();
                    ref.setGitProjectId(gitlabProject.getGitProjectId());
                    ref.setRepositoryUrl(gitlabProject.getRepositoryUrl());
                    ref.setDescription(gitlabProject.getDescription());

                    gitProjectRepository.persist(ref);
                    log.info(" Imported reference project from GitLab: " + ref.getGitProjectId());

                } catch (Exception e) {
                    log.error("Failed to fetch project from GitLab", e);
                    throw new IllegalArgumentException(
                            "Reference project not found (DB ID or GitLab ID): " + request.getReferenceProjectId());
                }
            } else {
                log.info(" Using reference project with GitLab ID: " + ref.getGitProjectId());
            }
            labEvaluation.setReferenceProject(ref);
        }

        labEvaluationRepository.persist(labEvaluation);

        // Only create student groups if students exist
        List<StudentGroup> studentGroups = students.isEmpty()
                ? new ArrayList<>()
                : formStudentGroups(request, students, labEvaluation);

        String displayName = teachingUnit.getCode() + " - " + request.getName();
        String path = sanitizeGroupName(teachingUnit.getCode() + "-" + request.getName() + "-" + labEvaluation.getId());

        GitLabGroup gitLabGroup = gitLabApiService.createGroup(displayName, path, gitlabToken);
        gitLabGroupRepository.persist(gitLabGroup);

        List<StudentGroupDTO> dtoList = new ArrayList<>();
        String gitlabAdminToken = null;
        if (request.getGitlabAdminToken() != null && !request.getGitlabAdminToken().isEmpty()) {
            gitlabAdminToken = request.getGitlabAdminToken();
        }

        for (StudentGroup group : studentGroups) {
            GitProject project;
            if (labEvaluation.getReferenceProject() != null) {
                project = gitLabApiService.forkProject(
                        Long.valueOf(labEvaluation.getReferenceProject().getGitProjectId()),
                        Long.valueOf(gitLabGroup.getGitlabGroupId()),
                        group.getName(),
                        gitlabToken);
                project.setIsFork(true);
            } else {
                project = gitLabApiService.createProject(
                        group.getName(),
                        Long.valueOf(gitLabGroup.getGitlabGroupId()),
                        gitlabToken);
                project.setIsFork(false);
            }

            project.setGitLabGroup(gitLabGroup);
            project.setStudentGroup(group);
            gitProjectRepository.persist(project);

            group.setGitProject(project);
            studentGroupRepository.persist(group);

            // 8. ADD TEACHER TO PROJECT
            String teacherGitlabUsername = teacher.getGitlabUsername() != null && !teacher.getGitlabUsername().isEmpty()
                    ? teacher.getGitlabUsername()
                    : teacher.getUsername();
            Long teacherGitLabId = gitLabApiService.getUserIdByUsername(teacherGitlabUsername, gitlabToken);
            gitLabApiService.addMemberToProject(
                    Long.valueOf(project.getGitProjectId()),
                    teacherGitLabId,
                    50,
                    gitlabToken,
                    request.getEndDate());

            // 9. ADD STUDENTS TO PROJECT
            List<String> usernames = group.getStudents().stream()
                    .map(Users::getUsername)
                    .toList();

            List<Long> studentIds = new ArrayList<>();
            for (Users student : group.getStudents()) {
                // Use gitlabUsername if configured, otherwise fallback to username
                String gitlabUsername = (student.getGitlabUsername() != null && !student.getGitlabUsername().isEmpty())
                        ? student.getGitlabUsername()
                        : student.getUsername();

                Long studentId = null;
                try {
                    studentId = gitLabApiService.getUserIdByUsername(gitlabUsername, gitlabToken);
                    log.info("[GitLab] Found user '{}' in GitLab (ID: {})", gitlabUsername, studentId);
                } catch (Exception e) {
                    if (gitlabAdminToken != null) {
                        log.info("[GitLab] User '{}' not found in GitLab. Creating via admin token...", gitlabUsername);
                        String email = null;
                        String name = null;
                        if (student instanceof Student) {
                            email = ((Student) student).getEmail();
                            name = ((Student) student).getFirstName() + " " + ((Student) student).getLastName();
                        } else {
                            email = gitlabUsername + "@example.com";
                            name = student.getUsername();
                        }
                        studentId = gitLabApiService.createUser(gitlabUsername, email, name, gitlabAdminToken);
                    } else {
                        throw new Exception("GitLab user not found: " + gitlabUsername
                                + " (database user: " + student.getUsername() + ")"
                                + ". Please configure gitlabUsername in user profile or provide an admin token to create the user.");
                    }
                }
                studentIds.add(studentId);
            }

            for (Long id : studentIds) {
                gitLabApiService.addMemberToProject(
                        Long.valueOf(project.getGitProjectId()),
                        id,
                        30,
                        gitlabToken,
                        request.getEndDate());
            }

            // 10. BUILD DTO
            StudentGroupDTO dto = new StudentGroupDTO();
            dto.setId(group.getId());
            dto.setName(group.getName());
            dto.setGroupSize(group.getGroupSize());
            dto.setStudentUsernames(usernames);
            dto.setGitProjectId(project.getId());
            dto.setGitProjectUrl(project.getRepositoryUrl());
            dtoList.add(dto);
        }

        // -----------------------------------------------------
        // 11. RETURN RESPONSE
        // -----------------------------------------------------

        CreateEvaluationResponse response = new CreateEvaluationResponse();
        response.setEvaluationId(labEvaluation.getId());
        response.setEvaluationName(labEvaluation.getName());
        response.setGitLabGroupUrl(gitLabGroup.getUrl());
        response.setStudentGroups(dtoList);
        response.setMessage("Evaluation created successfully!");

        return response;
    }

    // ---------------------------------------------------------
    // GROUP CREATION CODE
    // ---------------------------------------------------------

    private List<StudentGroup> formStudentGroups(CreateEvaluationRequest request, List<Student> students,
            LabEvaluation lab) {

        List<StudentGroup> groups = new ArrayList<>();

        if (request.getGroupCreationMode() == GroupCreationMode.MANUAL) {

            for (ManualGroupRequest mg : request.getManualGroups()) {

                StudentGroup group = new StudentGroup();
                group.setName(mg.getGroupName());
                group.setCreationMode(GroupCreationMode.MANUAL);
                group.setLabEvaluation(lab);

                List<Student> groupStudents = mg.getStudentUsernames().stream()
                        .map(username -> students.stream()
                                .filter(s -> s.getUsername().equals(username))
                                .findFirst()
                                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + username)))
                        .toList();

                group.setStudents(groupStudents);
                group.setGroupSize(groupStudents.size());

                studentGroupRepository.persist(group);
                groups.add(group);
            }

        } else {

            List<Student> shuffled = new ArrayList<>(students);
            Collections.shuffle(shuffled);

            int index = 1;

            for (int i = 0; i < shuffled.size(); i += request.getGroupSize()) {
                List<Student> slice = shuffled.subList(i, Math.min(i + request.getGroupSize(), shuffled.size()));

                StudentGroup group = new StudentGroup();
                group.setName("Group-" + index++);
                group.setCreationMode(GroupCreationMode.RANDOM);
                group.setLabEvaluation(lab);
                group.setStudents(slice);
                group.setGroupSize(slice.size());

                studentGroupRepository.persist(group);
                groups.add(group);
            }
        }

        return groups;
    }

    private String sanitizeGroupName(String input) {
        return input.toLowerCase()
                .replaceAll("[^a-z0-9-]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
