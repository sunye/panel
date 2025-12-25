package capstone.core.service;

import capstone.core.entity.gitlab.GitLabGroup;
import capstone.core.entity.labevaluation.GitProject;

import java.util.List;

/**
 * Service for interacting with GitLab API
 */
public interface GitLabApiService {

        /**
         * Create a new GitLab user (admin only)
         */
        Long createUser(String username, String email, String name, String adminToken) throws Exception;

        /**
         * Create a new GitLab group with a custom display name and path
         */
        GitLabGroup createGroup(String displayName, String path, String teacherToken) throws Exception;

        /**
         * Create a new GitLab project inside a GitLab group
         */
        GitProject createProject(String projectName, Long gitlabGroupId, String teacherToken) throws Exception;

        /**
         * Fork an existing GitLab project into a group
         */
        GitProject forkProject(Long sourceProjectId, Long targetGroupId, String forkName, String teacherToken)
                        throws Exception;

        /**
         * Add a member to a GitLab project with a specific role
         */
        void addMemberToProject(Long gitlabProjectId, Long gitlabUserId, Integer accessLevel, String teacherToken,
                        java.sql.Date expiresAt)
                        throws Exception;

        /**
         * Add a member to a GitLab group with a specific role
         */
        void addMemberToGroup(Long gitlabGroupId, Long gitlabUserId, Integer accessLevel, String teacherToken,
                        java.sql.Date expiresAt)
                        throws Exception;

        /**
         * Retrieve user ID by GitLab username
         */
        Long getUserIdByUsername(String username, String teacherToken) throws Exception;

        /**
         * Retrieve GitLab user IDs for multiple usernames
         */
        List<Long> getUserIdsByUsernames(List<String> usernames, String teacherToken) throws Exception;

        /**
         * Retrieve a project by its ID
         */
        GitProject getProject(Long projectId, String token) throws Exception;
}
