package io.github.kevin_puertos.EasyPokeAPI;

import io.github.kevin_puertos.EasyPokeAPI.exception.exeptions.InvalidJSON;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

@Component
@NoArgsConstructor
public class HelpersFunctions {

    public void validateRequiredFields(JsonNode root, String... requiredPaths) {
        List<String> missingFields = new ArrayList<>();

        for (String path : requiredPaths) {
            if (!hasValidNode(root, path)) {
                missingFields.add(path);
            }
        }

        if (!missingFields.isEmpty()) {
            throw new InvalidJSON("The JSON is missing required fields: " + String.join(", ", missingFields));
        }
    }



    public boolean hasValidNode(JsonNode root, String path) {
        if (root == null || root.isMissingNode()) {
            return false;
        }

        JsonNode current = root;
        for (String key : path.split("\\.")) {
            current = current.path(key);
            if (current.isMissingNode() || current.isNull()) {
                return false;
            }
        }
        if (current.isTextual() && current.asText().isBlank()) {
            return false;
        }

        return true;
    }

}
