/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.hr.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;

/**
 * Generated Model for T_ClearanceLine
 * 
 * @author iDempiere (generated)
 * @version Release 12 - $Id$
 */
@org.adempiere.base.Model(table = "T_ClearanceLine")
public class X_T_ClearanceLine extends PO implements I_T_ClearanceLine, I_Persistent {

	/**
	 *
	 */
	private static final long serialVersionUID = 20250826L;

	/** Standard Constructor */
	public X_T_ClearanceLine(Properties ctx, int T_ClearanceLine_ID, String trxName) {
		super(ctx, T_ClearanceLine_ID, trxName);
		/**
		 * if (T_ClearanceLine_ID == 0) { setIsConfirmed (false); // N
		 * setT_ClearanceLine_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_ClearanceLine(Properties ctx, int T_ClearanceLine_ID, String trxName, String... virtualColumns) {
		super(ctx, T_ClearanceLine_ID, trxName, virtualColumns);
		/**
		 * if (T_ClearanceLine_ID == 0) { setIsConfirmed (false); // N
		 * setT_ClearanceLine_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_ClearanceLine(Properties ctx, String T_ClearanceLine_UU, String trxName) {
		super(ctx, T_ClearanceLine_UU, trxName);
		/**
		 * if (T_ClearanceLine_UU == null) { setIsConfirmed (false); // N
		 * setT_ClearanceLine_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_ClearanceLine(Properties ctx, String T_ClearanceLine_UU, String trxName, String... virtualColumns) {
		super(ctx, T_ClearanceLine_UU, trxName, virtualColumns);
		/**
		 * if (T_ClearanceLine_UU == null) { setIsConfirmed (false); // N
		 * setT_ClearanceLine_ID (0); setValue (null); }
		 */
	}

	/** Load Constructor */
	public X_T_ClearanceLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * AccessLevel
	 * 
	 * @return 3 - Client - Org
	 */
	protected int get_AccessLevel() {
		return accessLevel.intValue();
	}

	/** Load Meta Data */
	protected POInfo initPO(Properties ctx) {
		POInfo poi = POInfo.getPOInfo(ctx, Table_ID, get_TrxName());
		return poi;
	}

	public String toString() {
		StringBuilder sb = new StringBuilder("X_T_ClearanceLine[").append(get_ID()).append("]");
		return sb.toString();
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException {
		return (org.compiere.model.I_C_BPartner) MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
				.getPO(getC_BPartner_ID(), get_TrxName());
	}

	/**
	 * Set Business Partner.
	 * 
	 * @param C_BPartner_ID Identifies a Business Partner
	 */
	public void setC_BPartner_ID(int C_BPartner_ID) {
		if (C_BPartner_ID < 1)
			set_Value(COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value(COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/**
	 * Get Business Partner.
	 * 
	 * @return Identifies a Business Partner
	 */
	public int getC_BPartner_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Date Confirm.
	 * 
	 * @param DateConfirm Date Confirm of this Order
	 */
	public void setDateConfirm(Timestamp DateConfirm) {
		set_Value(COLUMNNAME_DateConfirm, DateConfirm);
	}

	/**
	 * Get Date Confirm.
	 * 
	 * @return Date Confirm of this Order
	 */
	public Timestamp getDateConfirm() {
		return (Timestamp) get_Value(COLUMNNAME_DateConfirm);
	}

	/**
	 * Set Transaction Date.
	 * 
	 * @param DateTrx Transaction Date
	 */
	public void setDateTrx(Timestamp DateTrx) {
		set_Value(COLUMNNAME_DateTrx, DateTrx);
	}

	/**
	 * Get Transaction Date.
	 * 
	 * @return Transaction Date
	 */
	public Timestamp getDateTrx() {
		return (Timestamp) get_Value(COLUMNNAME_DateTrx);
	}

	/**
	 * Set Description.
	 * 
	 * @param Description Optional short description of the record
	 */
	public void setDescription(String Description) {
		set_Value(COLUMNNAME_Description, Description);
	}

	/**
	 * Get Description.
	 * 
	 * @return Optional short description of the record
	 */
	public String getDescription() {
		return (String) get_Value(COLUMNNAME_Description);
	}

	public org.eevolution.model.I_HR_Department getHR_Department() throws RuntimeException {
		return (org.eevolution.model.I_HR_Department) MTable
				.get(getCtx(), org.eevolution.model.I_HR_Department.Table_ID)
				.getPO(getHR_Department_ID(), get_TrxName());
	}

	/**
	 * Set Payroll Department.
	 * 
	 * @param HR_Department_ID Payroll Department
	 */
	public void setHR_Department_ID(int HR_Department_ID) {
		if (HR_Department_ID < 1)
			set_Value(COLUMNNAME_HR_Department_ID, null);
		else
			set_Value(COLUMNNAME_HR_Department_ID, Integer.valueOf(HR_Department_ID));
	}

	/**
	 * Get Payroll Department.
	 * 
	 * @return Payroll Department
	 */
	public int getHR_Department_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Comment/Help.
	 * 
	 * @param Help Comment or Hint
	 */
	public void setHelp(String Help) {
		set_Value(COLUMNNAME_Help, Help);
	}

	/**
	 * Get Comment/Help.
	 * 
	 * @return Comment or Hint
	 */
	public String getHelp() {
		return (String) get_Value(COLUMNNAME_Help);
	}

	/**
	 * Set Confirmed.
	 * 
	 * @param IsConfirmed Assignment is confirmed
	 */
	public void setIsConfirmed(boolean IsConfirmed) {
		set_Value(COLUMNNAME_IsConfirmed, Boolean.valueOf(IsConfirmed));
	}

	/**
	 * Get Confirmed.
	 * 
	 * @return Assignment is confirmed
	 */
	public boolean isConfirmed() {
		Object oo = get_Value(COLUMNNAME_IsConfirmed);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Clearance Line.
	 * 
	 * @param T_ClearanceLine_ID Clearance Line
	 */
	public void setT_ClearanceLine_ID(int T_ClearanceLine_ID) {
		if (T_ClearanceLine_ID < 1)
			set_ValueNoCheck(COLUMNNAME_T_ClearanceLine_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_T_ClearanceLine_ID, Integer.valueOf(T_ClearanceLine_ID));
	}

	/**
	 * Get Clearance Line.
	 * 
	 * @return Clearance Line
	 */
	public int getT_ClearanceLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_ClearanceLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set T_ClearanceLine_UU.
	 * 
	 * @param T_ClearanceLine_UU T_ClearanceLine_UU
	 */
	public void setT_ClearanceLine_UU(String T_ClearanceLine_UU) {
		set_Value(COLUMNNAME_T_ClearanceLine_UU, T_ClearanceLine_UU);
	}

	/**
	 * Get T_ClearanceLine_UU.
	 * 
	 * @return T_ClearanceLine_UU
	 */
	public String getT_ClearanceLine_UU() {
		return (String) get_Value(COLUMNNAME_T_ClearanceLine_UU);
	}

	public I_T_Clearance getT_Clearance() throws RuntimeException {
		return (I_T_Clearance) MTable.get(getCtx(), I_T_Clearance.Table_ID).getPO(getT_Clearance_ID(), get_TrxName());
	}

	/**
	 * Set Clearance.
	 * 
	 * @param T_Clearance_ID Clearance
	 */
	public void setT_Clearance_ID(int T_Clearance_ID) {
		if (T_Clearance_ID < 1)
			set_Value(COLUMNNAME_T_Clearance_ID, null);
		else
			set_Value(COLUMNNAME_T_Clearance_ID, Integer.valueOf(T_Clearance_ID));
	}

	/**
	 * Get Clearance.
	 * 
	 * @return Clearance
	 */
	public int getT_Clearance_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_Clearance_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Search Key.
	 * 
	 * @param Value Search key for the record in the format required - must be
	 *              unique
	 */
	public void setValue(String Value) {
		set_Value(COLUMNNAME_Value, Value);
	}

	/**
	 * Get Search Key.
	 * 
	 * @return Search key for the record in the format required - must be unique
	 */
	public String getValue() {
		return (String) get_Value(COLUMNNAME_Value);
	}

	public static final String COLUMNNAME_Processed = "Processed";

	public void setProcessed(boolean Processed) {
		set_Value(COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}
	public boolean isProcessed() {
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	//
	public static final String COLUMNNAME_Comments = "Comments";

	public void setComments(String Comments) {
		set_Value(COLUMNNAME_Comments, Comments);
	}

	public String getComments() {
		return (String) get_Value(COLUMNNAME_Comments);
	}

}