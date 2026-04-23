package org.sysnova.model;

import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MLocation;
import org.compiere.util.Env;

/**
 * Data Holder for saving Business Partner (Header) and Location (Child)
 * Similar to InvoiceDataHolder.
 */
public class BPartnerDataHolder {

	private Vector<Object> bpHeaderVector;
	private Vector<Object> bpLocationVector;

	public BPartnerDataHolder(Vector<Object> bpHeaderVector, Vector<Object> bpLocationVector) {
		this.bpHeaderVector = bpHeaderVector;
		this.bpLocationVector = bpLocationVector;
	}

	/**
	 * Creates or updates Business Partner + Location
	 */
	public String saveAndCompleteBPartner(String trxName) {
		try {
			String name = (String) bpHeaderVector.get(0);
			String value = (String) bpHeaderVector.get(1);
			int groupID = (int) bpHeaderVector.get(2);
			boolean isCustomer = (boolean) bpHeaderVector.get(3);
			boolean isVendor = (boolean) bpHeaderVector.get(4);
			boolean isEmployee = (boolean) bpHeaderVector.get(5);

			// Check existing
			int C_BPartner_ID = org.compiere.util.DB.getSQLValue(trxName,
					"SELECT C_BPartner_ID FROM C_BPartner WHERE Value=? AND AD_Client_ID=?",
					value, Env.getAD_Client_ID(Env.getCtx()));

			MBPartner bp = (C_BPartner_ID > 0)
					? new MBPartner(Env.getCtx(), C_BPartner_ID, trxName)
					: new MBPartner(Env.getCtx(), 0, trxName);

			bp.setName(name);
			bp.setValue(value);
			bp.setC_BP_Group_ID(groupID);
			bp.setIsCustomer(isCustomer);
			bp.setIsVendor(isVendor);
			bp.setIsEmployee(isEmployee);

			bp.saveEx();

			if (bpLocationVector != null && !bpLocationVector.isEmpty()) {
				saveLocation(bp, trxName);
			}

			return "Business Partner " + bp.getValue() + " saved successfully.";
		} catch (Exception e) {
			e.printStackTrace();
			return "error: " + e.getMessage();
		}
	}

	private void saveLocation(MBPartner bp, String trxName) {
		try {
			String address1 = (String) bpLocationVector.get(0);
			String address2 = (String) bpLocationVector.get(1);
			String city = (String) bpLocationVector.get(2);
			String postal = (String) bpLocationVector.get(3);
			int C_Country_ID = (int) bpLocationVector.get(4);
			boolean isBillTo = (boolean) bpLocationVector.get(5);
			boolean isShipTo = (boolean) bpLocationVector.get(6);
			boolean isPayFrom = (boolean) bpLocationVector.get(7);
			String phone = (String) bpLocationVector.get(8);

			MLocation location = new MLocation(Env.getCtx(), 0, trxName);
			location.setAddress1(address1 != null ? address1 : "");
			location.setAddress2(address2 != null ? address2 : "");
			location.setCity(city != null ? city : "");
			location.setPostal(postal != null ? postal : "");
			if (C_Country_ID > 0)
				location.setC_Country_ID(C_Country_ID);
			location.saveEx();

			MBPartnerLocation bpl = new MBPartnerLocation(bp);
			bpl.setC_Location_ID(location.getC_Location_ID());
			bpl.setIsBillTo(isBillTo);
			bpl.setIsShipTo(isShipTo);
			bpl.setIsPayFrom(isPayFrom);
			bpl.setPhone(phone != null ? phone : "");
			bpl.saveEx();

		} catch (Exception e) {
			throw new AdempiereException("Error saving location: " + e.getMessage());
		}
	}
}
