package com.iab.gpp.encoder.section;

import com.iab.gpp.encoder.datatype.FixedIntegerList;
import com.iab.gpp.encoder.datatype.IntegerSet;
import com.iab.gpp.encoder.error.DecodingException;
import com.iab.gpp.encoder.error.InvalidFieldException;
import com.iab.gpp.encoder.field.UsNatField;
import com.iab.gpp.encoder.segment.Base64Segment;
import com.iab.gpp.encoder.segment.EncodableSegment;
import com.iab.gpp.encoder.segment.UsNatLegacyCoreSegment;
import java.util.ArrayList;
import java.util.List;
import java.util.PrimitiveIterator;

public class UsNat extends AbstractUsSection<UsNatField> {

  public static final int ID = 7;
  public static final int VERSION = 3;
  public static final String NAME = "usnat";

  private static final int GPC_SUBSECTION_ID = 1;

  // Version 3 strings start with the 6 bit SectionId (7, 'H' in base64url). Version 1 and 2
  // strings have no header and start with the 6 bit Version instead.
  private static final char HEADER_PREFIX = 'H';

  private static final int HEADER = 0;
  private static final int CORE = 1;
  private static final int GPC = 2;
  private static final int LEGACY_CORE = 3;
  private static final int LEGACY_GPC = 4;

  public UsNat() {
    super(
        new Base64Segment<>(UsNatField.USNAT_HEADER_SEGMENT_FIELD_NAMES),
        new Base64Segment<>(UsNatField.USNAT_CORE_SEGMENT_FIELD_NAMES),
        new Base64Segment<>(UsNatField.USNAT_GPC_SEGMENT_FIELD_NAMES),
        new UsNatLegacyCoreSegment(),
        new Base64Segment<>(UsNatField.USNAT_LEGACY_GPC_SEGMENT_FIELD_NAMES, true));
  }

  public UsNat(CharSequence encodedString) {
    this();
    decode(encodedString);
  }

  @Override
  public int getId() {
    return UsNat.ID;
  }

  @Override
  public String getName() {
    return UsNat.NAME;
  }

  @Override
  public int getVersion() {
    return (Integer) this.getFieldValue(UsNatField.VERSION);
  }

  @Override
  protected final void doDecode(CharSequence encodedString) {
    List<CharSequence> encodedSegments = SlicedCharSequence.split(encodedString, '.');
    CharSequence first = encodedSegments.get(0);
    if (first.length() > 0 && first.charAt(0) == HEADER_PREFIX) {
      decodeWithHeader(encodedSegments);
    } else {
      decodeLegacy(encodedSegments);
    }
  }

  private void decodeWithHeader(List<CharSequence> encodedSegments) {
    int numEncodedSegments = encodedSegments.size();
    if (numEncodedSegments < 2) {
      throw new DecodingException("Section contains too few segments");
    }
    EncodableSegment<UsNatField> header = getSegment(HEADER);
    header.decode(encodedSegments.get(0));
    Integer version = (Integer) header.getFieldValue(UsNatField.VERSION);
    if (version < VERSION) {
      throw new DecodingException("Unsupported usnat version " + version + " with a header");
    }
    getSegment(CORE).decode(encodedSegments.get(1));
    int next = 2;
    PrimitiveIterator.OfInt it =
        ((IntegerSet) header.getFieldValue(UsNatField.SUB_SECTIONS)).iterator();
    while (it.hasNext()) {
      int subSectionId = it.nextInt();
      if (next >= numEncodedSegments) {
        throw new DecodingException("Section contains too few segments");
      }
      CharSequence encodedSegment = encodedSegments.get(next++);
      if (subSectionId == GPC_SUBSECTION_ID) {
        getSegment(GPC).decode(encodedSegment);
      }
    }
  }

  private void decodeLegacy(List<CharSequence> encodedSegments) {
    EncodableSegment<UsNatField> legacyCore = getSegment(LEGACY_CORE);
    EncodableSegment<UsNatField> legacyGpc = getSegment(LEGACY_GPC);
    legacyCore.decode(encodedSegments.get(0));
    boolean gpcSegmentIncluded = encodedSegments.size() > 1;
    if (gpcSegmentIncluded) {
      legacyGpc.decode(encodedSegments.get(1));
    }
    legacyGpc.setFieldValue(UsNatField.GPC_SEGMENT_INCLUDED, gpcSegmentIncluded);

    Integer version = (Integer) legacyCore.getFieldValue(UsNatField.VERSION);
    if (version < 1 || version >= VERSION) {
      throw new DecodingException("Unsupported usnat version " + version);
    }
    getSegment(HEADER).setFieldValue(UsNatField.VERSION, version);
    getSegment(GPC).setFieldValue(UsNatField.GPC, legacyGpc.getFieldValue(UsNatField.GPC));
  }

  @Override
  protected final CharSequence doEncode() {
    int version = getVersion();
    if (version < VERSION) {
      return encodeLegacy(version);
    }

    // the GPC subsection is required, and no other subsection is defined
    IntegerSet subSections = getSubSections();
    subSections.clear();
    subSections.addInt(GPC_SUBSECTION_ID);

    List<CharSequence> encodedSegments = new ArrayList<>(3);
    encodedSegments.add(getSegment(HEADER).encodeCharSequence());
    encodedSegments.add(getSegment(CORE).encodeCharSequence());
    encodedSegments.add(getSegment(GPC).encodeCharSequence());
    return SlicedCharSequence.join('.', encodedSegments);
  }

  private CharSequence encodeLegacy(int version) {
    EncodableSegment<UsNatField> legacyCore = getSegment(LEGACY_CORE);
    EncodableSegment<UsNatField> legacyGpc = getSegment(LEGACY_GPC);
    legacyCore.setFieldValue(UsNatField.VERSION, version);
    legacyGpc.setFieldValue(UsNatField.GPC, getGpc());

    List<CharSequence> encodedSegments = new ArrayList<>(2);
    encodedSegments.add(legacyCore.encodeCharSequence());
    if ((Boolean) legacyGpc.getFieldValue(UsNatField.GPC_SEGMENT_INCLUDED)) {
      encodedSegments.add(legacyGpc.encodeCharSequence());
    }
    return SlicedCharSequence.join('.', encodedSegments);
  }

  @Override
  protected void onSet(UsNatField fieldName) {
    int version = getVersion();
    int from = version >= VERSION ? HEADER : LEGACY_CORE;
    int to = version >= VERSION ? GPC : LEGACY_GPC;
    for (int i = from; i <= to; i++) {
      if (getSegment(i).hasField(fieldName)) {
        return;
      }
    }
    throw new InvalidFieldException(fieldName + " is not part of usnat version " + version);
  }

  public IntegerSet getSubSections() {
    return (IntegerSet) this.getFieldValue(UsNatField.SUB_SECTIONS);
  }

  public Integer getMspaVersion() {
    return (Integer) this.getFieldValue(UsNatField.MSPA_VERSION);
  }

  public Integer getMspaNotice() {
    return (Integer) this.getFieldValue(UsNatField.MSPA_NOTICE);
  }

  public Integer getMspaOptOut() {
    return (Integer) this.getFieldValue(UsNatField.MSPA_OPT_OUT);
  }

  public Integer getMspaId() {
    return (Integer) this.getFieldValue(UsNatField.MSPA_ID);
  }

  public Boolean getGpc() {
    return (Boolean) this.getFieldValue(UsNatField.GPC);
  }

  public Boolean getGpcSegmentIncluded() {
    if (getVersion() >= VERSION) {
      return true;
    }
    return (Boolean) this.getFieldValue(UsNatField.GPC_SEGMENT_INCLUDED);
  }

  // version 1 and 2 fields, only populated when a version 1 or 2 string was decoded

  public Integer getSharingNotice() {
    return (Integer) this.getFieldValue(UsNatField.SHARING_NOTICE);
  }

  public Integer getSaleOptOutNotice() {
    return (Integer) this.getFieldValue(UsNatField.SALE_OPT_OUT_NOTICE);
  }

  public Integer getSharingOptOutNotice() {
    return (Integer) this.getFieldValue(UsNatField.SHARING_OPT_OUT_NOTICE);
  }

  public Integer getTargetedAdvertisingOptOutNotice() {
    return (Integer) this.getFieldValue(UsNatField.TARGETED_ADVERTISING_OPT_OUT_NOTICE);
  }

  public Integer getSensitiveDataProcessingOptOutNotice() {
    return (Integer) this.getFieldValue(UsNatField.SENSITIVE_DATA_PROCESSING_OPT_OUT_NOTICE);
  }

  public Integer getSensitiveDataLimitUseNotice() {
    return (Integer) this.getFieldValue(UsNatField.SENSITIVE_DATA_LIMIT_USE_NOTICE);
  }

  public Integer getSaleOptOut() {
    return (Integer) this.getFieldValue(UsNatField.SALE_OPT_OUT);
  }

  public Integer getSharingOptOut() {
    return (Integer) this.getFieldValue(UsNatField.SHARING_OPT_OUT);
  }

  public Integer getTargetedAdvertisingOptOut() {
    return (Integer) this.getFieldValue(UsNatField.TARGETED_ADVERTISING_OPT_OUT);
  }

  public FixedIntegerList getSensitiveDataProcessing() {
    return (FixedIntegerList) this.getFieldValue(UsNatField.SENSITIVE_DATA_PROCESSING);
  }

  public FixedIntegerList getKnownChildSensitiveDataConsents() {
    return (FixedIntegerList) this.getFieldValue(UsNatField.KNOWN_CHILD_SENSITIVE_DATA_CONSENTS);
  }

  public Integer getPersonalDataConsents() {
    return (Integer) this.getFieldValue(UsNatField.PERSONAL_DATA_CONSENTS);
  }

  public Integer getMspaCoveredTransaction() {
    return (Integer) this.getFieldValue(UsNatField.MSPA_COVERED_TRANSACTION);
  }

  public Integer getMspaOptOutOptionMode() {
    return (Integer) this.getFieldValue(UsNatField.MSPA_OPT_OUT_OPTION_MODE);
  }

  public Integer getMspaServiceProviderMode() {
    return (Integer) this.getFieldValue(UsNatField.MSPA_SERVICE_PROVIDER_MODE);
  }
}
