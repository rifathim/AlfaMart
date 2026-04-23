package org.sysnova.model;

import java.sql.Timestamp;
import java.util.Calendar;

import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInvoice;
import org.compiere.model.MLocation;
import org.compiere.model.MLocator;
import org.compiere.model.MMovement;
import org.compiere.model.MProduction;
import org.compiere.model.PO;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class VATMushakNoGenerate {

	public String setMushakNo(PO po) {

		String MushakNo = "";
		int C_DocType_ID = po.get_ValueAsInt("C_DocType_ID");
		if (C_DocType_ID <= 0) {
			return "No DocType";
		}
		MDocType doctype = new MDocType(Env.getCtx(), C_DocType_ID, po.get_TrxName());
		//Not Required Musok No-- Rifat Added 
		if (po.get_Table_ID() == MInventory.Table_ID) { 
			if(doctype.getDocNoSequence().getName().compareTo("Cost Adjustment")==0)
			{
				return null;
			}
		}
		//Rifat End 
		int M_Warehouse_ID = po.get_ValueAsInt("M_Warehouse_ID");
		
		if (M_Warehouse_ID <= 0) {// For contractual Production Receive

			int M_Locator_ID = po.get_ValueAsInt("M_Locator_ID");
			if (M_Locator_ID > 0) {
				MLocator loc = new MLocator(Env.getCtx(), M_Locator_ID, po.get_TrxName());
				M_Warehouse_ID = loc.getM_Warehouse_ID();
			}
		}

		if (M_Warehouse_ID <= 0) {
			return "No Depot";
		}

		Timestamp mushokDate = null;
		if (po.get_Table_ID() == MInvoice.Table_ID) {
			mushokDate = (Timestamp) po.get_Value(MInvoice.COLUMNNAME_DateAcct);
		}
		if (po.get_Table_ID() == MMovement.Table_ID || po.get_Table_ID() == MProduction.Table_ID
				|| po.get_Table_ID() == MInventory.Table_ID) {
			mushokDate = (Timestamp) po.get_Value(MMovement.COLUMNNAME_MovementDate);
		}

		Calendar cal = Calendar.getInstance();
		cal.setTime(mushokDate);
		int year = cal.get(cal.YEAR);
		int month = cal.get(cal.MONTH)+1; 

		String sql = "select T_DocumentNo_ID from T_DocumentNo where calendaryear = " + year + " and C_DocType_ID = "
				+ C_DocType_ID + " and M_Warehouse_ID = " + M_Warehouse_ID + " and isActive ='Y' ";
		int T_DocumentNo_ID = DB.getSQLValue(po.get_TrxName(), sql);

		
		String prefix = "";
		if (doctype.getDocNoSequence_ID() > 0) {
			if (doctype.getDocNoSequence().getPrefix() != null && !doctype.getDocNoSequence().getPrefix().isEmpty()) {
				prefix = doctype.getDocNoSequence().getPrefix();
			}
		}

		X_T_DocumentNo vatDocs = new X_T_DocumentNo(Env.getCtx(), T_DocumentNo_ID, po.get_TrxName());
		DB.getDatabase().forUpdate(vatDocs, 120);
		int currentNext = 1000;
		if (T_DocumentNo_ID > 0) {
			currentNext = vatDocs.getCurrentNext();
		} else {
			vatDocs.setC_DocType_ID(C_DocType_ID);
			vatDocs.setM_Warehouse_ID(M_Warehouse_ID);
			vatDocs.setCalendarYear(year);
		}
		String yearPart = "";
		if(month >=1 && month <= 6) {
			yearPart = (year-1) + "-" + year;
		}else {
			yearPart = year + "-" + (year + 1);
		}
		MushakNo = prefix + currentNext + "/" + yearPart;

		// time need to think
		if (po.set_ValueOfColumnReturningBoolean("MushakNo", MushakNo)) {
			vatDocs.setCurrentNext(currentNext + 1);
		} else {
			return "Mushak No not saved.";
		}

		if (!vatDocs.save()) {
			return "Mushak No not saved.";
		}

		return null;
	}
	
	public String setMushakNoBINWise(PO po) {

		String MushakNo = "";

		int AD_Org_ID = po.get_ValueAsInt("AD_Org_ID");
		int C_DocType_ID = po.get_ValueAsInt("C_DocType_ID");
		
		if (AD_Org_ID <= 0) {
			return "No BIN";
		}
		if (C_DocType_ID <= 0) {
			return "No DocType";
		}

		//
		Timestamp mushokDate = null;
		if (po.get_Table_ID() == X_T_VDS.Table_ID || po.get_Table_ID() == MPaymentInovice.Table_ID ) {
			mushokDate = (Timestamp) po.get_Value(X_T_VDS.COLUMNNAME_DateAcct);
		}
		
		Calendar cal = Calendar.getInstance();
		cal.setTime(mushokDate);
		int year = cal.get(cal.YEAR);
		int month = cal.get(cal.MONTH)+1; 
		
		String sql = "select T_DocumentNo_ID from T_DocumentNo where calendaryear = " + year + " and C_DocType_ID = "
				+ C_DocType_ID + " and AD_Org_ID = " + AD_Org_ID + " and isActive ='Y' ";
		int T_DocumentNo_ID = DB.getSQLValue(po.get_TrxName(), sql);

		MDocType doctype = new MDocType(Env.getCtx(), C_DocType_ID, po.get_TrxName());
		String prefix = "";
		if (doctype.getDocNoSequence_ID() > 0) {
			if (doctype.getDocNoSequence().getPrefix() != null && !doctype.getDocNoSequence().getPrefix().isEmpty()) {
				prefix = doctype.getDocNoSequence().getPrefix();
			}
		}

		X_T_DocumentNo vatDocs = new X_T_DocumentNo(Env.getCtx(), T_DocumentNo_ID, po.get_TrxName());
		DB.getDatabase().forUpdate(vatDocs, 120);
		int currentNext = 1000;
		if (T_DocumentNo_ID > 0) {
			currentNext = vatDocs.getCurrentNext();
		} else {
			vatDocs.setC_DocType_ID(C_DocType_ID);
			vatDocs.setAD_Org_ID(AD_Org_ID);
			vatDocs.setCalendarYear(year);
		}
		
		String yearPart = "";
		if(month >=1 && month <= 6) {
			yearPart = (year-1) + "-" + year;
		}else {
			yearPart = year + "-" + (year + 1);
		}
		MushakNo = prefix + currentNext + "/" + yearPart;

		// time need to think
		if (po.set_ValueOfColumnReturningBoolean("MushakNo", MushakNo)) {
			vatDocs.setCurrentNext(currentNext + 1);
		} else {
			return "Mushak No not saved.";
		}

		if (!vatDocs.save()) {
			return "Mushak No not saved.";
		}

		return null;
	}

}
