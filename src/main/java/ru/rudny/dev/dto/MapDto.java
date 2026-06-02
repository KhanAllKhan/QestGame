package ru.rudny.dev.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class MapDto {
    @JsonProperty("current_node")
    private String currentNode;
    @JsonProperty("visited_nodes")
    private List<String> visitedNodes;
    private List<NodeDto> nodes;
    private List<EdgeDto> edges;
    private List<DistrictDto> districts;

    @Data
    public static class NodeDto {
        private String id;
        @JsonProperty("district_id")
        private String districtId;
        @JsonProperty("has_source")
        private boolean hasSource;
    }

    @Data
    public static class EdgeDto {
        private String from;
        private String to;
        private String type;     // road | bridge
        private boolean blocked; // заблокировано событием
    }

    @Data
    public static class DistrictDto {
        private String id;
        private String name;
        private String description;
    }
}

