package it.pagopa.pn.workflowmanager.action.searchaddress;

import it.pagopa.pn.workflowmanager.dto.address.DigitalAddressSourceInt;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@AllArgsConstructor
public class ChannelAddressSourceConfigResolver {

    public List<DigitalAddressSourceInt> resolveSources(ChannelType channel, Campaign campaign) {
        var configuration = Objects.requireNonNull(
                campaign.getDigitalAddressSearchConfiguration(),
                "digitalAddressSearchConfiguration cannot be empty"
        );

        return switch (channel) {
            case PEC -> Objects.requireNonNull(configuration.getPec());
            case SMS -> Objects.requireNonNull(configuration.getSms());
            case EMAIL -> Objects.requireNonNull(configuration.getEmail());
            default -> List.of();
        };
    }
}
