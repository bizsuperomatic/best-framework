package be.hexter.hexter.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotGameVersion implements Serializable {

    private String id;
    private String name;
    private String description;
    private String icon;
    private int rows;
    private int columns;
    private List<String> symbols;
    private Map<String, Integer> payouts;
}
