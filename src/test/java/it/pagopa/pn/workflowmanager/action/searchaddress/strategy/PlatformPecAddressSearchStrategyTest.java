package it.pagopa.pn.workflowmanager.action.searchaddress.strategy;

import it.pagopa.pn.workflowmanager.action.searchaddress.AddressSearchContext;
import it.pagopa.pn.workflowmanager.action.searchaddress.dto.SourceSearchOutcome;
import it.pagopa.pn.workflowmanager.dto.address.InformalDigitalAddressInt;
import it.pagopa.pn.workflowmanager.dto.address.LegalDigitalAddressInt;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.DigitalAddressSearchConfiguration;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationRecipientInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationSenderInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.RecipientTypeInt;
import it.pagopa.pn.workflowmanager.service.AddressBookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlatformPecAddressSearchStrategyTest {

    @Mock
    private AddressBookService addressBookService;
    @InjectMocks
    private PlatformPecAddressSearchStrategy strategy;

    @Test
    void shouldReturnTosNotAcceptedWhenConsentIsMissing() {
        AddressSearchContext context = buildContext();
        when(addressBookService.areMandatoryConsentsAccepted(any(), any())).thenReturn(false);

        SourceSearchOutcome outcome = strategy.search(context);

        assertFalse(outcome.found());
        assertFalse(outcome.tosAccepted());
        assertNull(outcome.address());
    }

    @Test
    void shouldReturnNotFoundWhenConsentsOkAndNoPecAddress() {
        AddressSearchContext context = buildContext();
        when(addressBookService.areMandatoryConsentsAccepted(any(), any())).thenReturn(true);

        SourceSearchOutcome outcome = strategy.search(context);

        assertFalse(outcome.found());
        assertTrue(outcome.tosAccepted());
        assertNull(outcome.address());
    }

    @Test
    void shouldReturnFoundWhenConsentsOkAndPecAddressExists() {
        AddressSearchContext context = buildContext();
        when(addressBookService.getPlatformAddresses(any(), any())).thenReturn(Optional.of(
                LegalDigitalAddressInt.builder().type(LegalDigitalAddressInt.LEGAL_DIGITAL_ADDRESS_TYPE.PEC).build()
        ));

        when(addressBookService.areMandatoryConsentsAccepted(any(), any())).thenReturn(true);

        SourceSearchOutcome outcome = strategy.search(context);

        assertTrue(outcome.found());
        assertTrue(outcome.tosAccepted());
        assertNotNull(outcome.address());
        assertEquals(InformalDigitalAddressInt.INFORMAL_DIGITAL_ADDRESS_TYPE.PEC, outcome.address().getType());
    }

    @Test
    void shouldReturnNotFoundWhenSercqAddressExistsButSercqDisabled() {
        AddressSearchContext context = buildContext(false);
        when(addressBookService.getPlatformAddresses(any(), any())).thenReturn(Optional.of(
                LegalDigitalAddressInt.builder().type(LegalDigitalAddressInt.LEGAL_DIGITAL_ADDRESS_TYPE.SERCQ).build()
        ));
        when(addressBookService.areMandatoryConsentsAccepted(any(), any())).thenReturn(true);

        SourceSearchOutcome outcome = strategy.search(context);

        assertFalse(outcome.found());
        assertTrue(outcome.tosAccepted());
        assertNull(outcome.address());
    }

    @Test
    void shouldReturnFoundWhenSercqAddressExistsAndSercqEnabled() {
        AddressSearchContext context = buildContext(true);
        when(addressBookService.getPlatformAddresses(any(), any())).thenReturn(Optional.of(
                LegalDigitalAddressInt.builder().type(LegalDigitalAddressInt.LEGAL_DIGITAL_ADDRESS_TYPE.SERCQ).build()
        ));
        when(addressBookService.areMandatoryConsentsAccepted(any(), any())).thenReturn(true);

        SourceSearchOutcome outcome = strategy.search(context);

        assertTrue(outcome.found());
        assertTrue(outcome.tosAccepted());
        assertEquals(InformalDigitalAddressInt.INFORMAL_DIGITAL_ADDRESS_TYPE.SERCQ, outcome.address().getType());
    }

    private AddressSearchContext buildContext() {
        return buildContext(false);
    }

    private AddressSearchContext buildContext(boolean sercqEnabled) {
        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .internalId("PID")
                .recipientType(RecipientTypeInt.PF)
                .build();
        NotificationInt notification = NotificationInt.builder()
                .iun("IUN")
                .sentAt(Instant.now())
                .sender(NotificationSenderInt.builder().paId("PA").build())
                .recipients(List.of(recipient))
                .build();
        Campaign campaign = Campaign.builder()
                .digitalAddressSearchConfiguration(DigitalAddressSearchConfiguration.builder().sercqEnabled(sercqEnabled).build())
                .build();
        return new AddressSearchContext(ChannelType.PEC, Instant.now(), notification, 0, 0, campaign);
    }

}

