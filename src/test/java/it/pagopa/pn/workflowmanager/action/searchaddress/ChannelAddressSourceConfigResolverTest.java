package it.pagopa.pn.workflowmanager.action.searchaddress;

import it.pagopa.pn.workflowmanager.dto.address.DigitalAddressSourceInt;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.DigitalAddressSearchConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ChannelAddressSourceConfigResolverTest {

    private final ChannelAddressSourceConfigResolver resolver = new ChannelAddressSourceConfigResolver();

    @Test
    void resolveSourcesReturnsConfiguredPecSources() {
        Campaign campaign = campaign(
                DigitalAddressSearchConfiguration.builder()
                        .pec(List.of(DigitalAddressSourceInt.PLATFORM, DigitalAddressSourceInt.SPECIAL))
                        .sms(List.of(DigitalAddressSourceInt.SPECIAL))
                        .email(List.of(DigitalAddressSourceInt.GENERAL))
                        .build()
        );

        assertThat(resolver.resolveSources(ChannelType.PEC, campaign))
                .containsExactly(DigitalAddressSourceInt.PLATFORM, DigitalAddressSourceInt.SPECIAL);
    }

    @Test
    void resolveSourcesReturnsConfiguredSmsSources() {
        Campaign campaign = campaign(
                DigitalAddressSearchConfiguration.builder()
                        .pec(List.of())
                        .sms(List.of(DigitalAddressSourceInt.SPECIAL))
                        .email(List.of())
                        .build()
        );

        assertThat(resolver.resolveSources(ChannelType.SMS, campaign))
                .containsExactly(DigitalAddressSourceInt.SPECIAL);
    }

    @Test
    void resolveSourcesReturnsConfiguredEmailSources() {
        Campaign campaign = campaign(
                DigitalAddressSearchConfiguration.builder()
                        .pec(List.of())
                        .sms(List.of())
                        .email(List.of(DigitalAddressSourceInt.GENERAL))
                        .build()
        );

        assertThat(resolver.resolveSources(ChannelType.EMAIL, campaign))
                .containsExactly(DigitalAddressSourceInt.GENERAL);
    }

    @Test
    void resolveSourcesReturnsEmptyListForUnsupportedChannel() {
        Campaign campaign = campaign(DigitalAddressSearchConfiguration.builder()
                .pec(List.of(DigitalAddressSourceInt.PLATFORM))
                .sms(List.of(DigitalAddressSourceInt.SPECIAL))
                .email(List.of(DigitalAddressSourceInt.GENERAL))
                .build());

        assertThat(resolver.resolveSources(ChannelType.IO, campaign)).isEmpty();
    }

    @Test
    void resolveSourcesThrowsWhenCampaignConfigurationIsMissing() {
        Campaign campaign = Campaign.builder().build();

        assertThatNullPointerException()
                .isThrownBy(() -> resolver.resolveSources(ChannelType.PEC, campaign))
                .withMessage("digitalAddressSearchConfiguration cannot be empty");
    }

    @Test
    void resolveSourcesThrowsWhenChannelConfigurationIsMissing() {
        Campaign campaign = campaign(DigitalAddressSearchConfiguration.builder().build());

        assertThatNullPointerException()
                .isThrownBy(() -> resolver.resolveSources(ChannelType.PEC, campaign));
    }

    private static Campaign campaign(DigitalAddressSearchConfiguration configuration) {
        return Campaign.builder()
                .campaignId("CAMPAIGN-001")
                .digitalAddressSearchConfiguration(configuration)
                .build();
    }
}
