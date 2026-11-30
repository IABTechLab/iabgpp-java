package com.iab.gpp.encoder.section;

import com.iab.gpp.encoder.error.DecodingException;
import com.iab.gpp.encoder.error.InvalidFieldException;
import com.iab.gpp.encoder.error.ValidationException;
import com.iab.gpp.encoder.field.UsNatField;
import java.util.Arrays;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UsNatTest {

  @Test
  public void testEncode1() {
    UsNat usNat = new UsNat();
    Assertions.assertEquals("HDABYA.AgAA.QA", usNat.encode());
  }

  @Test
  public void testEncode2() {
    UsNat usNat = new UsNat();

    usNat.setFieldValue(UsNatField.MSPA_VERSION, 1);
    usNat.setFieldValue(UsNatField.MSPA_NOTICE, 1);
    usNat.setFieldValue(UsNatField.MSPA_OPT_OUT, 2);
    usNat.setFieldValue(UsNatField.MSPA_ID, 1234);
    usNat.setFieldValue(UsNatField.GPC, true);

    Assertions.assertEquals("HDABYA.BYTS.YA", usNat.encode());
  }

  @Test
  public void testEncodeMaxValues() {
    UsNat usNat = new UsNat();

    usNat.setFieldValue(UsNatField.MSPA_VERSION, 63);
    usNat.setFieldValue(UsNatField.MSPA_NOTICE, 2);
    usNat.setFieldValue(UsNatField.MSPA_OPT_OUT, 1);
    usNat.setFieldValue(UsNatField.MSPA_ID, 16383);

    Assertions.assertEquals("HDABYA._n__.QA", usNat.encode());
  }

  @Test
  public void testEncodeAlwaysIncludesGpcSubsection() {
    UsNat usNat = new UsNat("HDAA.BYTS");
    Assertions.assertEquals(Set.of(), usNat.getSubSections());

    usNat.setFieldValue(UsNatField.GPC, true);

    Assertions.assertEquals("HDABYA.BYTS.YA", usNat.encode());
    Assertions.assertEquals(Set.of(1), usNat.getSubSections());
  }

  @Test
  public void testSetInvalidValues() {
    UsNat usNat = new UsNat();

    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.MSPA_NOTICE, 0));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.MSPA_NOTICE, 3));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.MSPA_OPT_OUT, 3));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.MSPA_OPT_OUT, -1));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.MSPA_ID, -1));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.MSPA_ID, 16384));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.VERSION, 0));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.VERSION, 4));
  }

  @Test
  public void testSetFieldOutsideVersion() {
    UsNat usNat = new UsNat();
    Assertions.assertThrows(
        InvalidFieldException.class, () -> usNat.setFieldValue(UsNatField.SHARING_NOTICE, 1));
    Assertions.assertThrows(
        InvalidFieldException.class,
        () -> usNat.setFieldValue(UsNatField.GPC_SEGMENT_INCLUDED, false));

    usNat.setFieldValue(UsNatField.VERSION, 2);
    Assertions.assertThrows(
        InvalidFieldException.class, () -> usNat.setFieldValue(UsNatField.MSPA_NOTICE, 1));
    Assertions.assertThrows(
        InvalidFieldException.class, () -> usNat.setFieldValue(UsNatField.MSPA_ID, 1));
  }

  @Test
  public void testDecode1() throws DecodingException {
    UsNat usNat = new UsNat("HDABYA.BYTS.YA");

    Assertions.assertEquals(3, usNat.getVersion());
    Assertions.assertEquals(Set.of(1), usNat.getSubSections());
    Assertions.assertEquals(1, usNat.getMspaVersion());
    Assertions.assertEquals(1, usNat.getMspaNotice());
    Assertions.assertEquals(2, usNat.getMspaOptOut());
    Assertions.assertEquals(1234, usNat.getMspaId());
    Assertions.assertEquals(true, usNat.getGpc());
    Assertions.assertEquals(true, usNat.getGpcSegmentIncluded());
    Assertions.assertEquals("HDABYA.BYTS.YA", usNat.encode());
  }

  @Test
  public void testDecodeMaxValues() throws DecodingException {
    UsNat usNat = new UsNat("HDABYA._n__.QA");

    Assertions.assertEquals(63, usNat.getMspaVersion());
    Assertions.assertEquals(2, usNat.getMspaNotice());
    Assertions.assertEquals(1, usNat.getMspaOptOut());
    Assertions.assertEquals(16383, usNat.getMspaId());
    Assertions.assertEquals(false, usNat.getGpc());
  }

  @Test
  public void testDecodeAndReencode() {
    UsNat usNat = new UsNat("HDABYA.BYTS.YA");
    usNat.setFieldValue(UsNatField.MSPA_OPT_OUT, 1);
    usNat.setFieldValue(UsNatField.GPC, false);

    UsNat decoded = new UsNat(usNat.encode());
    Assertions.assertEquals(1, decoded.getMspaVersion());
    Assertions.assertEquals(1, decoded.getMspaNotice());
    Assertions.assertEquals(1, decoded.getMspaOptOut());
    Assertions.assertEquals(1234, decoded.getMspaId());
    Assertions.assertEquals(false, decoded.getGpc());
  }

  @Test
  public void testEncodeV2() {
    UsNat usNat = new UsNat();
    usNat.setFieldValue(UsNatField.VERSION, 2);

    Assertions.assertEquals("CAAAAAAAAABA.QA", usNat.encode());
  }

  @Test
  public void testEncodeV2WithValues() {
    UsNat usNat = new UsNat();
    usNat.setFieldValue(UsNatField.VERSION, 2);

    usNat.setFieldValue(UsNatField.SHARING_NOTICE, 1);
    usNat.setFieldValue(UsNatField.SALE_OPT_OUT_NOTICE, 1);
    usNat.setFieldValue(UsNatField.SHARING_OPT_OUT_NOTICE, 1);
    usNat.setFieldValue(UsNatField.TARGETED_ADVERTISING_OPT_OUT_NOTICE, 1);
    usNat.setFieldValue(UsNatField.SENSITIVE_DATA_PROCESSING_OPT_OUT_NOTICE, 1);
    usNat.setFieldValue(UsNatField.SENSITIVE_DATA_LIMIT_USE_NOTICE, 1);
    usNat.setFieldValue(UsNatField.SALE_OPT_OUT, 1);
    usNat.setFieldValue(UsNatField.SHARING_OPT_OUT, 1);
    usNat.setFieldValue(UsNatField.TARGETED_ADVERTISING_OPT_OUT, 1);
    usNat.setFieldValue(
        UsNatField.SENSITIVE_DATA_PROCESSING,
        Arrays.asList(2, 1, 0, 2, 1, 0, 2, 1, 0, 2, 1, 0, 2, 1, 0, 2));
    usNat.setFieldValue(UsNatField.KNOWN_CHILD_SENSITIVE_DATA_CONSENTS, Arrays.asList(2, 1, 0));
    usNat.setFieldValue(UsNatField.PERSONAL_DATA_CONSENTS, 1);
    usNat.setFieldValue(UsNatField.MSPA_COVERED_TRANSACTION, 1);
    usNat.setFieldValue(UsNatField.MSPA_OPT_OUT_OPTION_MODE, 1);
    usNat.setFieldValue(UsNatField.MSPA_SERVICE_PROVIDER_MODE, 2);
    usNat.setFieldValue(UsNatField.GPC, true);

    Assertions.assertEquals("CVVVkkkkkpFY.YA", usNat.encode());
  }

  @Test
  public void testEncodeV2WithGpcSegmentExcluded() {
    UsNat usNat = new UsNat();
    usNat.setFieldValue(UsNatField.VERSION, 2);
    usNat.setFieldValue(UsNatField.GPC_SEGMENT_INCLUDED, false);
    Assertions.assertEquals("CAAAAAAAAABA", usNat.encode());
  }

  @Test
  public void testSetInvalidV2Values() {
    UsNat usNat = new UsNat();
    usNat.setFieldValue(UsNatField.VERSION, 2);

    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.SHARING_NOTICE, -1));
    Assertions.assertThrows(
        ValidationException.class, () -> usNat.setFieldValue(UsNatField.SALE_OPT_OUT_NOTICE, 3));
    Assertions.assertThrows(
        ValidationException.class,
        () -> usNat.setFieldValue(UsNatField.TARGETED_ADVERTISING_OPT_OUT_NOTICE, 4));
    Assertions.assertThrows(
        ValidationException.class,
        () ->
            usNat.setFieldValue(
                UsNatField.SENSITIVE_DATA_PROCESSING,
                Arrays.asList(0, 1, 2, 3, 0, 1, 2, 0, 0, 1, 2, 0)));
    Assertions.assertThrows(
        ValidationException.class,
        () ->
            usNat.setFieldValue(
                UsNatField.KNOWN_CHILD_SENSITIVE_DATA_CONSENTS, Arrays.asList(0, 3)));
    Assertions.assertThrows(
        ValidationException.class,
        () -> usNat.setFieldValue(UsNatField.MSPA_COVERED_TRANSACTION, 0));
    Assertions.assertThrows(
        ValidationException.class,
        () -> usNat.setFieldValue(UsNatField.MSPA_SERVICE_PROVIDER_MODE, 3));
  }

  @Test
  public void testDecodeV2() throws DecodingException {
    UsNat usNat = new UsNat("CVVVkkkkkpFY.YA");

    Assertions.assertEquals(2, usNat.getVersion());
    Assertions.assertEquals(1, usNat.getSharingNotice());
    Assertions.assertEquals(1, usNat.getSaleOptOutNotice());
    Assertions.assertEquals(1, usNat.getSharingOptOutNotice());
    Assertions.assertEquals(1, usNat.getTargetedAdvertisingOptOutNotice());
    Assertions.assertEquals(1, usNat.getSensitiveDataProcessingOptOutNotice());
    Assertions.assertEquals(1, usNat.getSensitiveDataLimitUseNotice());
    Assertions.assertEquals(1, usNat.getSaleOptOut());
    Assertions.assertEquals(1, usNat.getSharingOptOut());
    Assertions.assertEquals(1, usNat.getTargetedAdvertisingOptOut());
    Assertions.assertEquals(
        Arrays.asList(2, 1, 0, 2, 1, 0, 2, 1, 0, 2, 1, 0, 2, 1, 0, 2),
        usNat.getSensitiveDataProcessing());
    Assertions.assertEquals(Arrays.asList(2, 1, 0), usNat.getKnownChildSensitiveDataConsents());
    Assertions.assertEquals(1, usNat.getPersonalDataConsents());
    Assertions.assertEquals(1, usNat.getMspaCoveredTransaction());
    Assertions.assertEquals(1, usNat.getMspaOptOutOptionMode());
    Assertions.assertEquals(2, usNat.getMspaServiceProviderMode());
    Assertions.assertEquals(true, usNat.getGpc());
    Assertions.assertEquals(true, usNat.getGpcSegmentIncluded());
  }

  @Test
  public void testDecodeV2WithGpcSegmentExcluded() throws DecodingException {
    UsNat usNat = new UsNat("BVVVkkkkkpFY");

    Assertions.assertEquals(2, usNat.getVersion());
    Assertions.assertEquals(1, usNat.getSharingNotice());
    Assertions.assertEquals(1, usNat.getSaleOptOutNotice());
    Assertions.assertEquals(1, usNat.getSharingOptOutNotice());
    Assertions.assertEquals(1, usNat.getTargetedAdvertisingOptOutNotice());
    Assertions.assertEquals(1, usNat.getSensitiveDataProcessingOptOutNotice());
    Assertions.assertEquals(1, usNat.getSensitiveDataLimitUseNotice());
    Assertions.assertEquals(1, usNat.getSaleOptOut());
    Assertions.assertEquals(1, usNat.getSharingOptOut());
    Assertions.assertEquals(1, usNat.getTargetedAdvertisingOptOut());
    Assertions.assertEquals(
        Arrays.asList(2, 1, 0, 2, 1, 0, 2, 1, 0, 2, 1, 0, 2, 1, 0, 2),
        usNat.getSensitiveDataProcessing());
    Assertions.assertEquals(Arrays.asList(2, 1, 0), usNat.getKnownChildSensitiveDataConsents());
    Assertions.assertEquals(1, usNat.getPersonalDataConsents());
    Assertions.assertEquals(1, usNat.getMspaCoveredTransaction());
    Assertions.assertEquals(1, usNat.getMspaOptOutOptionMode());
    Assertions.assertEquals(2, usNat.getMspaServiceProviderMode());
    Assertions.assertEquals(false, usNat.getGpcSegmentIncluded());
  }

  @Test
  public void testDecodeBackwardsCompatibility() throws DecodingException {
    UsNat usNat = new UsNat("BVQqAAAACg");

    Assertions.assertEquals(1, usNat.getVersion());
    Assertions.assertEquals(1, usNat.getSharingNotice());
    Assertions.assertEquals(1, usNat.getSaleOptOutNotice());
    Assertions.assertEquals(1, usNat.getSharingOptOutNotice());
    Assertions.assertEquals(1, usNat.getTargetedAdvertisingOptOutNotice());
    Assertions.assertEquals(0, usNat.getSensitiveDataProcessingOptOutNotice());
    Assertions.assertEquals(0, usNat.getSensitiveDataLimitUseNotice());
    Assertions.assertEquals(2, usNat.getSaleOptOut());
    Assertions.assertEquals(2, usNat.getSharingOptOut());
    Assertions.assertEquals(2, usNat.getTargetedAdvertisingOptOut());
    Assertions.assertEquals(
        Arrays.asList(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), usNat.getSensitiveDataProcessing());
    Assertions.assertEquals(Arrays.asList(0, 0), usNat.getKnownChildSensitiveDataConsents());
    Assertions.assertEquals(2, usNat.getPersonalDataConsents());
    Assertions.assertEquals(2, usNat.getMspaCoveredTransaction());
    Assertions.assertEquals(0, usNat.getMspaOptOutOptionMode());
    Assertions.assertEquals(0, usNat.getMspaServiceProviderMode());
    Assertions.assertEquals(false, usNat.getGpc());
  }

  @Test
  public void testDecodeV2AndReencode() {
    UsNat usNat = new UsNat("CVVVkkkkkpFY.YA");
    usNat.setFieldValue(UsNatField.SHARING_NOTICE, 2);

    UsNat decoded = new UsNat(usNat.encode());
    Assertions.assertEquals(2, decoded.getVersion());
    Assertions.assertEquals(2, decoded.getSharingNotice());
    Assertions.assertEquals(1, decoded.getSaleOptOutNotice());
    Assertions.assertEquals(true, decoded.getGpc());
  }

  @Test
  public void testUpgradeV2ToV3() {
    UsNat usNat = new UsNat("CVVVkkkkkpFY.YA");
    usNat.setFieldValue(UsNatField.VERSION, 3);
    usNat.setFieldValue(UsNatField.MSPA_NOTICE, 1);
    usNat.setFieldValue(UsNatField.MSPA_OPT_OUT, 1);

    UsNat decoded = new UsNat(usNat.encode());
    Assertions.assertEquals(3, decoded.getVersion());
    Assertions.assertEquals(1, decoded.getMspaNotice());
    Assertions.assertEquals(1, decoded.getMspaOptOut());
    Assertions.assertEquals(true, decoded.getGpc());
  }

  @Test()
  public void testDecodeGarbage() {
    Assertions.assertThrows(DecodingException.class, () -> new UsNat("z").getSharingNotice());
    Assertions.assertThrows(DecodingException.class, () -> new UsNat("H").getMspaNotice());
    Assertions.assertThrows(DecodingException.class, () -> new UsNat("HDABYA").getMspaNotice());
    Assertions.assertThrows(
        DecodingException.class, () -> new UsNat("HDABYA.BYTS").getMspaNotice());
    Assertions.assertThrows(DecodingException.class, () -> new UsNat("HCABYA.BYTS.YA").getGpc());
  }
}
