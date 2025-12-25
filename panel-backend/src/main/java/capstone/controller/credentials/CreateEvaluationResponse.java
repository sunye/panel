package capstone.controller.credentials;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class CreateEvaluationResponse {

    private Long evaluationId;
    private String evaluationName;
    private String gitLabGroupUrl;
    private List<StudentGroupDTO> studentGroups;
    private String message;

}
