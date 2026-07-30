package com.scoolfy.api.registry.application.port.in;

import java.util.List;

public interface GetCatalogIncoming {
    List<String> getGrades();

    List<String> getGroups();
}
