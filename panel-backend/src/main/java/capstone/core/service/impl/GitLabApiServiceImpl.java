package capstone.core.service.impl;

import capstone.core.entity.gitlab.GitLabGroup;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.service.GitLabApiService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
@Slf4j
public class GitLabApiServiceImpl implements GitLabApiService {

    @Override
    public Long createUser(String username, String email, String name, String adminToken) throws Exception {
        Client client = ClientBuilder.newClient();
        try {
            Map<String, Object> payload = Map.of(
                    "username", username,
                    "email", email,
                    "name", name,
                    "reset_password", true);
            Response response = client.target(gitlabApiUrl + "/users")
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, adminToken)
                    .post(Entity.json(payload));
            if (response.getStatus() != 201) {
                String errorMsg = response.readEntity(String.class);
                throw new Exception("Failed to create GitLab user. Status: "
                        + response.getStatus() + ", Error: " + errorMsg);
            }
            Map<String, Object> data = response.readEntity(Map.class);
            return Long.valueOf((Integer) data.get("id"));
        } finally {
            client.close();
        }
    }

    @ConfigProperty(name = "gitlab.api.url", defaultValue = "http://localhost:8080/api/v4")
    private String gitlabApiUrl;

    private static final String PRIVATE_TOKEN_HEADER = "PRIVATE-TOKEN";

    @Override
    public GitLabGroup createGroup(String displayName, String path, String teacherToken) throws Exception {
        log.info("Creating GitLab group: {} (path={})", displayName, path);

        Client client = ClientBuilder.newClient();
        try {
            Map<String, Object> payload = Map.of(
                    "name", displayName,
                    "path", path,
                    "visibility", "private");

            Response response = client.target(gitlabApiUrl + "/groups")
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, teacherToken)
                    .post(Entity.json(payload));

            if (response.getStatus() != 201) {
                String errorMsg = response.readEntity(String.class);
                throw new Exception("Failed to create GitLab group. Status: "
                        + response.getStatus() + ", Error: " + errorMsg);
            }

            Map<String, Object> data = response.readEntity(Map.class);

            GitLabGroup group = new GitLabGroup();
            group.setGitlabGroupId((Integer) data.get("id"));
            group.setName((String) data.get("name"));
            group.setFullPath((String) data.get("full_path"));
            group.setUrl((String) data.get("web_url"));

            return group;

        } finally {
            client.close();
        }
    }

    @Override
    public GitProject createProject(String projectName, Long gitlabGroupId, String teacherToken) throws Exception {
        log.info("Creating GitLab project '{}' in group {}", projectName, gitlabGroupId);

        Client client = ClientBuilder.newClient();

        try {
            Map<String, Object> payload = Map.of(
                    "name", projectName,
                    "namespace_id", gitlabGroupId,
                    "visibility", "private",
                    "initialize_with_readme", true);

            Response response = client.target(gitlabApiUrl + "/projects")
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, teacherToken)
                    .post(Entity.json(payload));

            if (response.getStatus() != 201) {
                String errorMsg = response.readEntity(String.class);
                throw new Exception("Failed to create GitLab project. Status: "
                        + response.getStatus() + ", Error: " + errorMsg);
            }

            Map<String, Object> data = response.readEntity(Map.class);

            GitProject project = new GitProject();
            project.setGitProjectId((Integer) data.get("id"));
            project.setDescription((String) data.get("description"));
            project.setRepositoryUrl((String) data.get("http_url_to_repo"));

            return project;

        } finally {
            client.close();
        }
    }

    @Override
    public GitProject forkProject(Long sourceProjectId, Long targetGroupId, String forkName, String teacherToken)
            throws Exception {

        Client client = ClientBuilder.newClient();
        try {
            Map<String, Object> payload = Map.of(
                    "namespace_id", targetGroupId,
                    "name", forkName,
                    "path", forkName.toLowerCase().replaceAll("[^a-z0-9-]", "-"));

            Response response = client.target(gitlabApiUrl + "/projects/" + sourceProjectId + "/fork")
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, teacherToken)
                    .post(Entity.json(payload));

            if (response.getStatus() != 201) {
                String errorMsg = response.readEntity(String.class);
                throw new Exception("Failed to fork project. Status: " + response.getStatus() + ", Error: " + errorMsg);
            }

            Map<String, Object> data = response.readEntity(Map.class);

            GitProject project = new GitProject();
            project.setGitProjectId((Integer) data.get("id"));
            project.setDescription((String) data.get("description"));
            project.setRepositoryUrl((String) data.get("http_url_to_repo"));

            return project;

        } finally {
            client.close();
        }
    }

    @Override
    public void addMemberToProject(Long projectId, Long userId, Integer accessLevel, String teacherToken,
            java.sql.Date expiresAt)
            throws Exception {

        Client client = ClientBuilder.newClient();
        try {
            Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("user_id", userId);
            payload.put("access_level", accessLevel);

            // Add expiration date if provided (format: YYYY-MM-DD)
            if (expiresAt != null) {
                payload.put("expires_at", expiresAt.toString());
            }

            Response response = client.target(gitlabApiUrl + "/projects/" + projectId + "/members")
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, teacherToken)
                    .post(Entity.json(payload));

            if (response.getStatus() != 201 && response.getStatus() != 200) {
                throw new Exception("Failed to add project member.");
            }

        } finally {
            client.close();
        }
    }

    @Override
    public void addMemberToGroup(Long groupId, Long userId, Integer accessLevel, String teacherToken,
            java.sql.Date expiresAt) throws Exception {

        Client client = ClientBuilder.newClient();
        try {
            Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("user_id", userId);
            payload.put("access_level", accessLevel);

            // Add expiration date if provided (format: YYYY-MM-DD)
            if (expiresAt != null) {
                payload.put("expires_at", expiresAt.toString());
            }

            Response response = client.target(gitlabApiUrl + "/groups/" + groupId + "/members")
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, teacherToken)
                    .post(Entity.json(payload));

            if (response.getStatus() != 201 && response.getStatus() != 200) {
                throw new Exception("Failed to add group member.");
            }

        } finally {
            client.close();
        }
    }

    @Override
    public Long getUserIdByUsername(String username, String teacherToken) throws Exception {

        Client client = ClientBuilder.newClient();
        try {
            Response response = client.target(gitlabApiUrl + "/users")
                    .queryParam("username", username)
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, teacherToken)
                    .get();

            if (response.getStatus() != 200) {
                throw new Exception("Failed to find GitLab user: " + username);
            }

            List<Map<String, Object>> users = response.readEntity(List.class);
            if (users.isEmpty()) {
                throw new Exception("GitLab user not found: " + username);
            }

            return Long.valueOf((Integer) users.get(0).get("id"));

        } finally {
            client.close();
        }
    }

    @Override
    public List<Long> getUserIdsByUsernames(List<String> usernames, String teacherToken) throws Exception {
        List<Long> ids = new ArrayList<>();
        for (String u : usernames) {
            ids.add(getUserIdByUsername(u, teacherToken));
        }
        return ids;
    }

    @Override
    public GitProject getProject(Long projectId, String token) throws Exception {
        Client client = ClientBuilder.newClient();
        try {
            Response response = client.target(gitlabApiUrl + "/projects/" + projectId)
                    .request(MediaType.APPLICATION_JSON)
                    .header(PRIVATE_TOKEN_HEADER, token)
                    .get();

            if (response.getStatus() != 200) {
                throw new Exception("Failed to find GitLab project: " + projectId);
            }

            Map<String, Object> data = response.readEntity(Map.class);

            GitProject project = new GitProject();
            project.setGitProjectId((Integer) data.get("id"));
            project.setDescription((String) data.get("description"));
            project.setRepositoryUrl((String) data.get("http_url_to_repo"));

            return project;

        } finally {
            client.close();
        }
    }
}
