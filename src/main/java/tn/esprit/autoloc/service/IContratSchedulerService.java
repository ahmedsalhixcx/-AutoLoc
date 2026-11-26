package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ContratDTO;

import java.util.List;

public interface IContratSchedulerService {
    List<ContratDTO> identifierContratsSous48Heures();
}
