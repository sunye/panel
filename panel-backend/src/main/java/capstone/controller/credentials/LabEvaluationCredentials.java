package capstone.controller.credentials;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class LabEvaluationCredentials {

    private Long id;
    private String name;
    private Date startDate;
    private Date endDate;

}
