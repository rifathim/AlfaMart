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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for T_VDS
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_VDS")
public class X_T_VDS extends PO implements I_T_VDS, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241128L;

    /** Standard Constructor */
    public X_T_VDS (Properties ctx, int T_VDS_ID, String trxName)
    {
      super (ctx, T_VDS_ID, trxName);
      /** if (T_VDS_ID == 0)
        {
			setIsPaid (false);
// N
			setIsSOTrx (false);
// N
			setT_VDS_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_VDS (Properties ctx, int T_VDS_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_VDS_ID, trxName, virtualColumns);
      /** if (T_VDS_ID == 0)
        {
			setIsPaid (false);
// N
			setIsSOTrx (false);
// N
			setT_VDS_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_VDS (Properties ctx, String T_VDS_UU, String trxName)
    {
      super (ctx, T_VDS_UU, trxName);
      /** if (T_VDS_UU == null)
        {
			setIsPaid (false);
// N
			setIsSOTrx (false);
// N
			setT_VDS_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_VDS (Properties ctx, String T_VDS_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_VDS_UU, trxName, virtualColumns);
      /** if (T_VDS_UU == null)
        {
			setIsPaid (false);
// N
			setIsSOTrx (false);
// N
			setT_VDS_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_VDS (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_VDS[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException
	{
		return (org.compiere.model.I_C_DocType)MTable.get(getCtx(), org.compiere.model.I_C_DocType.Table_ID)
			.getPO(getC_DocType_ID(), get_TrxName());
	}

	/** Set Document Type.
		@param C_DocType_ID Document type or rules
	*/
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 0)
			set_Value (COLUMNNAME_C_DocType_ID, null);
		else
			set_Value (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	public int getC_DocType_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Document No.
		@param DocumentNo Document sequence number of the document
	*/
	public void setDocumentNo (String DocumentNo)
	{
		set_Value (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo()
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** Set Paid.
		@param IsPaid The document is fully paid
	*/
	public void setIsPaid (boolean IsPaid)
	{
		set_Value (COLUMNNAME_IsPaid, Boolean.valueOf(IsPaid));
	}

	/** Get Paid.
		@return The document is fully paid
	  */
	public boolean isPaid()
	{
		Object oo = get_Value(COLUMNNAME_IsPaid);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Sales Transaction.
		@param IsSOTrx This is a Sales Transaction
	*/
	public void setIsSOTrx (boolean IsSOTrx)
	{
		set_Value (COLUMNNAME_IsSOTrx, Boolean.valueOf(IsSOTrx));
	}

	/** Get Sales Transaction.
		@return This is a Sales Transaction
	  */
	public boolean isSOTrx()
	{
		Object oo = get_Value(COLUMNNAME_IsSOTrx);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set MushakNo.
		@param MushakNo MushakNo
	*/
	public void setMushakNo (String MushakNo)
	{
		set_Value (COLUMNNAME_MushakNo, MushakNo);
	}

	/** Get MushakNo.
		@return MushakNo	  */
	public String getMushakNo()
	{
		return (String)get_Value(COLUMNNAME_MushakNo);
	}

	/** Set Reference No.
		@param ReferenceNo Your customer or vendor number at the Business Partner&#039;s site
	*/
	public void setReferenceNo (String ReferenceNo)
	{
		set_Value (COLUMNNAME_ReferenceNo, ReferenceNo);
	}

	/** Get Reference No.
		@return Your customer or vendor number at the Business Partner&#039;s site
	  */
	public String getReferenceNo()
	{
		return (String)get_Value(COLUMNNAME_ReferenceNo);
	}

	/** Set VDS.
		@param T_VDS_ID VDS
	*/
	public void setT_VDS_ID (int T_VDS_ID)
	{
		if (T_VDS_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_VDS_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_VDS_ID, Integer.valueOf(T_VDS_ID));
	}

	/** Get VDS.
		@return VDS	  */
	public int getT_VDS_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_VDS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_VDS_UU.
		@param T_VDS_UU T_VDS_UU
	*/
	public void setT_VDS_UU (String T_VDS_UU)
	{
		set_Value (COLUMNNAME_T_VDS_UU, T_VDS_UU);
	}

	/** Get T_VDS_UU.
		@return T_VDS_UU	  */
	public String getT_VDS_UU()
	{
		return (String)get_Value(COLUMNNAME_T_VDS_UU);
	}
	

	/** Set Account Date.
		@param DateAcct Accounting Date
	*/
	public void setDateAcct (Timestamp DateAcct)
	{
		set_Value (COLUMNNAME_DateAcct, DateAcct);
	}

	/** Get Account Date.
		@return Accounting Date
	  */
	public Timestamp getDateAcct()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateAcct);
	}
	

	/** Set Total Amount.
		@param TotalAmt Total Amount
	*/
	public void setTotalAmt (BigDecimal TotalAmt)
	{
		set_Value (COLUMNNAME_TotalAmt, TotalAmt);
	}

	/** Get Total Amount.
		@return Total Amount
	  */
	public BigDecimal getTotalAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	/** Set Processed.
		@param Processed The document has been processed
	*/
	public void setProcessed (boolean Processed)
	{
		set_ValueNoCheck (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed()
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	
}