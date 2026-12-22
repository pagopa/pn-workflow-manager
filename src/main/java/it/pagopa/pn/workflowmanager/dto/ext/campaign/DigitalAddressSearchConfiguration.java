package it.pagopa.pn.workflowmanager.dto.ext.campaign;

import it.pagopa.pn.workflowmanager.dto.address.DigitalAddressSourceInt;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DigitalAddressSearchConfiguration {
    private Instant validFrom;
    private List<DigitalAddressSourceInt> pec;
    private List<DigitalAddressSourceInt> sms;
    private List<DigitalAddressSourceInt> email;
    private boolean sercqEnabled;
    private String source;
}
