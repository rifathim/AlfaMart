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

/** Generated Model for HR_HOSwape
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="HR_HOSwape")
public class X_HR_HOSwape extends PO implements I_HR_HOSwape, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250615L;

    /** Standard Constructor */
    public X_HR_HOSwape (Properties ctx, int HR_HOSwape_ID, String trxName)
    {
      super (ctx, HR_HOSwape_ID, trxName);
      /** if (HR_HOSwape_ID == 0)
        {
			setHR_HOSwape_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_HR_HOSwape (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_HR_HOSwape[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	/** Set card_no.
		@param card_no card_no
	*/
	public void setcard_no (String card_no)
	{
		set_Value (COLUMNNAME_card_no, card_no);
	}

	/** Get card_no.
		@return card_no	  */
	public String getcard_no()
	{
		return (String)get_Value(COLUMNNAME_card_no);
	}

	/** Set Dept.
		@param Dept Dept
	*/
	public void setDept (String Dept)
	{
		set_Value (COLUMNNAME_Dept, Dept);
	}

	/** Get Dept.
		@return Dept	  */
	public String getDept()
	{
		return (String)get_Value(COLUMNNAME_Dept);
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

	/** Set dt_date.
		@param dt_date dt_date
	*/
	public void setdt_date (Timestamp dt_date)
	{
		set_Value (COLUMNNAME_dt_date, dt_date);
	}

	/** Get dt_date.
		@return dt_date	  */
	public Timestamp getdt_date()
	{
		return (Timestamp)get_Value(COLUMNNAME_dt_date);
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

	/** Set HR_HOSwape.
		@param HR_HOSwape_ID HR_HOSwape
	*/
	public void setHR_HOSwape_ID (int HR_HOSwape_ID)
	{
		if (HR_HOSwape_ID < 1)
			set_ValueNoCheck (COLUMNNAME_HR_HOSwape_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_HR_HOSwape_ID, Integer.valueOf(HR_HOSwape_ID));
	}

	/** Get HR_HOSwape.
		@return HR_HOSwape	  */
	public int getHR_HOSwape_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_HOSwape_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_HOSwape_UU.
		@param HR_HOSwape_UU HR_HOSwape_UU
	*/
	public void setHR_HOSwape_UU (String HR_HOSwape_UU)
	{
		set_Value (COLUMNNAME_HR_HOSwape_UU, HR_HOSwape_UU);
	}

	/** Get HR_HOSwape_UU.
		@return HR_HOSwape_UU	  */
	public String getHR_HOSwape_UU()
	{
		return (String)get_Value(COLUMNNAME_HR_HOSwape_UU);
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

	/** Set node_no.
		@param node_no node_no
	*/
	public void setnode_no (String node_no)
	{
		set_Value (COLUMNNAME_node_no, node_no);
	}

	/** Get node_no.
		@return node_no	  */
	public String getnode_no()
	{
		return (String)get_Value(COLUMNNAME_node_no);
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

	/** Set work_no.
		@param work_no work_no
	*/
	public void setwork_no (String work_no)
	{
		set_Value (COLUMNNAME_work_no, work_no);
	}

	/** Get work_no.
		@return work_no	  */
	public String getwork_no()
	{
		return (String)get_Value(COLUMNNAME_work_no);
	}
}