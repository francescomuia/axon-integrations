package com.fmuiapps.axon.integrations.application.port.out;

import com.fmuiapps.axon.integrations.domain.model.Project;
import com.fmuiapps.axon.integrations.domain.model.Tag;

import java.util.List;

public interface GitlabPort {

    Project getProject(Long projectId);

    List<Tag> getTags(Long projectId);
}
