package it.pagopa.pn.workflowmanager.dto.ext.campaign;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class IOInfoInt {
    private String serviceId;
    private String serviceName;
}
