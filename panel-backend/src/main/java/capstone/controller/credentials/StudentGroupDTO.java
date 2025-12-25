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
public class StudentGroupDTO {

    private Long id;
    private String name;
    private Integer groupSize;
    private List<String> studentUsernames;
    private Long gitProjectId;
    private String gitProjectUrl;

}
