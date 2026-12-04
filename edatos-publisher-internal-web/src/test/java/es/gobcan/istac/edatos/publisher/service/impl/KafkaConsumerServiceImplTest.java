package es.gobcan.istac.edatos.publisher.service.impl;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.Before;
import org.junit.Test;
import org.siemac.metamac.srm.core.stream.message.AccessTypeEnumAvro;
import org.siemac.metamac.srm.core.stream.message.CodelistAvro;
import org.siemac.metamac.srm.core.stream.message.ProcStatusEnumAvro;

import es.gobcan.istac.edatos.publisher.core.service.ExternalCkanItemService;
import es.gobcan.istac.edatos.publisher.rest.common.mapper.ExternalCkanItemMapper;

/**
 * Restricted codelists (e.g. CL_NN) must never be published to CKAN, whatever their status.
 */
public class KafkaConsumerServiceImplTest {

    private KafkaConsumerServiceImpl kafkaConsumerService;
    private ConsumerProcessFacade    consumerProcessFacade;

    @Before
    public void setUp() {
        consumerProcessFacade = mock(ConsumerProcessFacade.class);
        kafkaConsumerService = new KafkaConsumerServiceImpl(consumerProcessFacade, mock(ExternalCkanItemService.class), mock(ExternalCkanItemMapper.class));
    }

    @Test
    public void testProcessCodelistPublicationEvent_restrictedCodelist_isDiscarded() {
        CodelistAvro codelist = buildExternallyPublishedCodelist(AccessTypeEnumAvro.RESTRICTED);

        kafkaConsumerService.processCodelistPublicationEvent(new ConsumerRecord<String, CodelistAvro>("topic", 0, 0L, "key", codelist));

        verify(consumerProcessFacade, never()).processCodelistPublicationMessage(any(CodelistAvro.class));
    }

    @Test
    public void testProcessCodelistPublicationEvent_publicCodelist_isProcessed() {
        CodelistAvro codelist = buildExternallyPublishedCodelist(AccessTypeEnumAvro.PUBLIC);
        when(consumerProcessFacade.processCodelistPublicationMessage(codelist)).thenReturn(mock(PublicationConsumerProcessResult.class));

        kafkaConsumerService.processCodelistPublicationEvent(new ConsumerRecord<String, CodelistAvro>("topic", 0, 0L, "key", codelist));

        verify(consumerProcessFacade).processCodelistPublicationMessage(codelist);
    }

    private CodelistAvro buildExternallyPublishedCodelist(AccessTypeEnumAvro accessType) {
        CodelistAvro codelist = new CodelistAvro();
        codelist.setAccessType(accessType);
        codelist.setProcStatus(ProcStatusEnumAvro.EXTERNALLY_PUBLISHED);
        codelist.setLatestVersionNumberPublic(Boolean.TRUE);
        return codelist;
    }
}
