package be.hexter.hexter.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotGameSpinResult {

    private String versionId;
    private String versionName;
    private List<String> board;
    private boolean win;
    private int bet;
    private int payout;
    private String message;
}
