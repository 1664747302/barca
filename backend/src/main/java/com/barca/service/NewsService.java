package com.barca.service;

import com.barca.dto.OfficialNewsDTO;
import com.barca.utils.Result;

import java.util.List;

public interface NewsService {

    Result<List<OfficialNewsDTO>> listOfficial();

    Result<OfficialNewsDTO> getOfficialDetail(String url);
}
