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
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_Family
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_Family")
public class X_T_HR_Family extends PO implements I_T_HR_Family, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250812L;

    /** Standard Constructor */
    public X_T_HR_Family (Properties ctx, int T_HR_Family_ID, String trxName)
    {
      super (ctx, T_HR_Family_ID, trxName);
      /** if (T_HR_Family_ID == 0)
        {
			setIsDependent (false);
// N
			setMemberType (null);
			setName (null);
			setT_HR_Family_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Family (Properties ctx, int T_HR_Family_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Family_ID, trxName, virtualColumns);
      /** if (T_HR_Family_ID == 0)
        {
			setIsDependent (false);
// N
			setMemberType (null);
			setName (null);
			setT_HR_Family_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Family (Properties ctx, String T_HR_Family_UU, String trxName)
    {
      super (ctx, T_HR_Family_UU, trxName);
      /** if (T_HR_Family_UU == null)
        {
			setIsDependent (false);
// N
			setMemberType (null);
			setName (null);
			setT_HR_Family_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Family (Properties ctx, String T_HR_Family_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Family_UU, trxName, virtualColumns);
      /** if (T_HR_Family_UU == null)
        {
			setIsDependent (false);
// N
			setMemberType (null);
			setName (null);
			setT_HR_Family_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Family (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuilder sb = new StringBuilder ("X_T_HR_Family[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartner_ID(), get_TrxName());
	}

	/** Set Business Partner.
		@param C_BPartner_ID Identifies a Business Partner
	*/
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1)
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner.
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set DOB.
		@param DOB Date of birth
	*/
	public void setDOB (Timestamp DOB)
	{
		set_Value (COLUMNNAME_DOB, DOB);
	}

	/** Get DOB.
		@return Date of birth
	  */
	public Timestamp getDOB()
	{
		return (Timestamp)get_Value(COLUMNNAME_DOB);
	}

	/** Set Description.
		@param Description Optional short description of the record
	*/
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription()
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Comment/Help.
		@param Help Comment or Hint
	*/
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp()
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set Dependent.
		@param IsDependent Also check access in dependent entities
	*/
	public void setIsDependent (boolean IsDependent)
	{
		set_Value (COLUMNNAME_IsDependent, Boolean.valueOf(IsDependent));
	}

	/** Get Dependent.
		@return Also check access in dependent entities
	  */
	public boolean isDependent()
	{
		Object oo = get_Value(COLUMNNAME_IsDependent);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Daughter = F */
	public static final String MEMBERTYPE_Daughter = "F";
	/** Son = M */
	public static final String MEMBERTYPE_Son = "M";
	/** Spouse = S */
	public static final String MEMBERTYPE_Spouse = "S";
	/** Set MemberType.
		@param MemberType MemberType
	*/
	public void setMemberType (String MemberType)
	{

		set_Value (COLUMNNAME_MemberType, MemberType);
	}

	/** Get MemberType.
		@return MemberType	  */
	public String getMemberType()
	{
		return (String)get_Value(COLUMNNAME_MemberType);
	}

	/** Set Name.
		@param Name Alphanumeric identifier of the entity
	*/
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName()
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set T_HR_Family.
		@param T_HR_Family_ID T_HR_Family
	*/
	public void setT_HR_Family_ID (int T_HR_Family_ID)
	{
		if (T_HR_Family_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_Family_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_Family_ID, Integer.valueOf(T_HR_Family_ID));
	}

	/** Get T_HR_Family.
		@return T_HR_Family	  */
	public int getT_HR_Family_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Family_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_Family_UU.
		@param T_HR_Family_UU T_HR_Family_UU
	*/
	public void setT_HR_Family_UU (String T_HR_Family_UU)
	{
		set_Value (COLUMNNAME_T_HR_Family_UU, T_HR_Family_UU);
	}

	/** Get T_HR_Family_UU.
		@return T_HR_Family_UU	  */
	public String getT_HR_Family_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_Family_UU);
	}

	/** Set Search Key.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}