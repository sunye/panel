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
public class ManualGroupRequest {

    private String groupName;
    private List<String> studentUsernames; // List of student usernames for this group

}
