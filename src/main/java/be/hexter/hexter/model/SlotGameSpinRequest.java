package be.hexter.hexter.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotGameSpinRequest {

    private String versionId;
    private Integer bet = 10;
}
