package org.sysnova.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MRequisition;
import org.compiere.model.MTable;

public class MRequisitionExt extends MRequisition {

	private static final long serialVersionUID = 1L;

	public MRequisitionExt(Properties ctx, int M_Requisition_ID, String trxName) {
		super(ctx, M_Requisition_ID, trxName);
	}

	public MRequisitionExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	// ===========================additional column
	public static final String COLUMNNAME_User2_ID = "User2_ID";

	public void setUser2_ID(int User2_ID) {
		if (User2_ID < 1)
			set_Value(COLUMNNAME_User2_ID, null);
		else
			set_Value(COLUMNNAME_User2_ID, Integer.valueOf(User2_ID));
	}

	public int getUser2_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_User2_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
	public org.compiere.model.I_C_ElementValue getUser2() throws RuntimeException
	{
		return (org.compiere.model.I_C_ElementValue)MTable.get(getCtx(), org.compiere.model.I_C_ElementValue.Table_ID)
			.getPO(getUser2_ID(), get_TrxName());
	}

	
	public static final String COLUMNNAME_AssignDate = "AssignDate";
	public static final String COLUMNNAME_AD_UserTo_ID = "AD_UserTo_ID";
	
	/** Set User/Contact.
	@param AD_User_ID User within the system - Internal or Business Partner Contact
	*/
	public void setAD_UserTo_ID (int AD_UserTo_ID)
	{
		if (AD_UserTo_ID < 1)
			set_Value (COLUMNNAME_AD_UserTo_ID, null);
		else
			set_Value (COLUMNNAME_AD_UserTo_ID, Integer.valueOf(AD_UserTo_ID));
	}
	
	/** Get User/Contact.
		@return User within the system - Internal or Business Partner Contact
	  */
	public int getAD_UserTo_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_UserTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set Assign Date.
		@param assignDate Assign Date	  */
	public void setAssignDate (Timestamp AssignDate)
	{
		set_Value (COLUMNNAME_AssignDate, AssignDate);
	}

	/** Get Assign Date.
		@return Assign Date	  */
	public Timestamp getAssignDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_AssignDate);
	}

	public static final String COLUMNNAME_DeliveryDate = "DeliveryDate";
	
	public void setDeliveryDate (Timestamp DeliveryDate)
	{
		set_Value (COLUMNNAME_DeliveryDate, DeliveryDate);
	}

	public Timestamp getDeliveryDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_DeliveryDate);
	}
	
	public static final String COLUMNNAME_User1_ID = "User1_ID";

	public void setUser1_ID(int User1_ID) {
		if (User1_ID < 1)
			set_Value(COLUMNNAME_User1_ID, null);
		else
			set_Value(COLUMNNAME_User1_ID, Integer.valueOf(User1_ID));
	}

	public int getUser1_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_User1_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
    public static final String COLUMNNAME_IsVetted = "IsVetted";
    public static final String COLUMNNAME_IsWaitingForVetting = "IsWaitingForVetting";
    public static final String COLUMNNAME_VettedDate = "VettedDate";
    public static final String COLUMNNAME_VettedReason = "VettedReason";
    public static final String COLUMNNAME_Vettedby_ID = "Vettedby_ID";
    public static final String COLUMNNAME_DateWorkComplete = "DateWorkComplete";
	
	public void setIsVetted (boolean IsVetted)
	{
		set_Value (COLUMNNAME_IsVetted, Boolean.valueOf(IsVetted));
	}

	public boolean isVetted()
	{
		Object oo = get_Value(COLUMNNAME_IsVetted);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	public void setIsWaitingForVetting (boolean IsWaitingForVetting)
	{
		set_Value (COLUMNNAME_IsWaitingForVetting, Boolean.valueOf(IsWaitingForVetting));
	}

	public boolean isWaitingForVetting()
	{
		Object oo = get_Value(COLUMNNAME_IsWaitingForVetting);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVettedDate(Timestamp VettedDate) {
		set_Value(COLUMNNAME_VettedDate, VettedDate);
	}

	public Timestamp getVettedDate() {
		return (Timestamp) get_Value(COLUMNNAME_VettedDate);
	}

	/**
	 * Set Vetted Reason.
	 * 
	 * @param VettedReason Vetted Reason
	 */
	public void setVettedReason(String VettedReason) {
		set_Value(COLUMNNAME_VettedReason, VettedReason);
	}

	public String getVettedReason() {
		return (String) get_Value(COLUMNNAME_VettedReason);
	}

	public org.compiere.model.I_AD_User getVettedby() throws RuntimeException {
		return (org.compiere.model.I_AD_User) MTable.get(getCtx(), org.compiere.model.I_AD_User.Table_ID)
				.getPO(getVettedby_ID(), get_TrxName());
	}

	public void setVettedby_ID(int Vettedby_ID) {
		if (Vettedby_ID < 1)
			set_Value(COLUMNNAME_Vettedby_ID, null);
		else
			set_Value(COLUMNNAME_Vettedby_ID, Integer.valueOf(Vettedby_ID));
	}

	public int getVettedby_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Vettedby_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
	public void setDateWorkComplete (Timestamp DateWorkComplete)
	{
		set_Value (COLUMNNAME_DateWorkComplete, DateWorkComplete);
	}
 
	public Timestamp getDateWorkComplete()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateWorkComplete);
	}
 	
}
