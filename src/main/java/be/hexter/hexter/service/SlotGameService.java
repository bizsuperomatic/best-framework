package be.hexter.hexter.service;

import java.util.List;

import be.hexter.hexter.model.SlotGameSpinResult;
import be.hexter.hexter.model.SlotGameVersion;

public interface SlotGameService {

    List<SlotGameVersion> getAvailableVersions();

    SlotGameSpinResult spin(String versionId, int bet);
}
