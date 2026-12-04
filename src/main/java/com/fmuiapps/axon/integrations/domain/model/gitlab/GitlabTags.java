package com.fmuiapps.axon.integrations.domain.model.gitlab;

import java.util.List;

public record GitlabTags(List<Tag> tags, Integer nextPage, Integer totalPage) {
}
