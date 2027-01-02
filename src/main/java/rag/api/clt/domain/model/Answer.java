package rag.api.clt.domain.model;

import java.util.List;

public record Answer(String text, List<String> sources) {
}
