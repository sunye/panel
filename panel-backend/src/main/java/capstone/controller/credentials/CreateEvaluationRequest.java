package capstone.controller.credentials;

import capstone.core.entity.studentgroup.GroupCreationMode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class CreateEvaluationRequest {

    private String name;
    private Date startDate;
    private Date endDate;
    private String teachingUnitCode;

    private Integer groupSize;
    private GroupCreationMode groupCreationMode;

    private Long referenceProjectId; 
    private List<ManualGroupRequest> manualGroups;

    private String teacherUsername; // Temp (dev) or extracted from JWT

    // 🔥 AJOUTÉS — pour permettre Create Project d'envoyer le token directement
    private String gitlabToken;     
    private String gitlabUsername;  
    // Optional admin token to allow backend to create missing GitLab users
    private String gitlabAdminToken;

}
