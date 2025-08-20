package com.tejas.manager.payload;

import lombok.Data;
import java.util.List;

import com.tejas.manager.dto.AgentDTO;


@Data
public class AddressResourcePayload {

    @Data
    public static class Range {
        private String start;
        private String end;
    }
    
    @Data
    public static class AddressSet {
        private List<Range> ipRangeList;
        private List<Range> portRangeList;
    }
    
    @Data
    public static class AddressSet2 {
        private List<String> ipRangeList;
        private List<String> portRangeList;
    }

    private AgentDTO agentDTO;
    private List<AddressSet> includedRange;
    private AddressSet2 excludedRange;

}
