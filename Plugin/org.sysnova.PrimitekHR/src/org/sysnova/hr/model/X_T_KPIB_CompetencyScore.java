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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/**
 * Generated Model for T_KPIB_CompetencyScore
 * 
 * @author iDempiere (generated)
 * @version Release 12 - $Id$
 */
@org.adempiere.base.Model(table = "T_KPIB_CompetencyScore")
public class X_T_KPIB_CompetencyScore extends PO implements I_T_KPIB_CompetencyScore, I_Persistent {

	/**
	 *
	 */
	private static final long serialVersionUID = 20250902L;

	/** Standard Constructor */
	public X_T_KPIB_CompetencyScore(Properties ctx, int T_KPIB_CompetencyScore_ID, String trxName) {
		super(ctx, T_KPIB_CompetencyScore_ID, trxName);
		/**
		 * if (T_KPIB_CompetencyScore_ID == 0) { setName (null);
		 * setT_KPIB_CompetencyScore_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIB_CompetencyScore(Properties ctx, int T_KPIB_CompetencyScore_ID, String trxName,
			String... virtualColumns) {
		super(ctx, T_KPIB_CompetencyScore_ID, trxName, virtualColumns);
		/**
		 * if (T_KPIB_CompetencyScore_ID == 0) { setName (null);
		 * setT_KPIB_CompetencyScore_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIB_CompetencyScore(Properties ctx, String T_KPIB_CompetencyScore_UU, String trxName) {
		super(ctx, T_KPIB_CompetencyScore_UU, trxName);
		/**
		 * if (T_KPIB_CompetencyScore_UU == null) { setName (null);
		 * setT_KPIB_CompetencyScore_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIB_CompetencyScore(Properties ctx, String T_KPIB_CompetencyScore_UU, String trxName,
			String... virtualColumns) {
		super(ctx, T_KPIB_CompetencyScore_UU, trxName, virtualColumns);
		/**
		 * if (T_KPIB_CompetencyScore_UU == null) { setName (null);
		 * setT_KPIB_CompetencyScore_ID (0); setValue (null); }
		 */
	}

	/** Load Constructor */
	public X_T_KPIB_CompetencyScore(Properties ctx, ResultSet rs, String trxName) {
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
		StringBuilder sb = new StringBuilder("X_T_KPIB_CompetencyScore[").append(get_ID()).append(",Name=")
				.append(getName()).append("]");
		return sb.toString();
	}

	/**
	 * Set AppraiserRating1.
	 * 
	 * @param AppraiserRating1 AppraiserRating1
	 */
	public void setAppraiserRating1(BigDecimal AppraiserRating1) {
		set_Value(COLUMNNAME_AppraiserRating1, AppraiserRating1);
	}

	/**
	 * Get AppraiserRating1.
	 * 
	 * @return AppraiserRating1
	 */
	public BigDecimal getAppraiserRating1() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_AppraiserRating1);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set ApraiserComments.
	 * 
	 * @param ApraiserComments ApraiserComments
	 */
	public void setApraiserComments(String ApraiserComments) {
		set_Value(COLUMNNAME_ApraiserComments, ApraiserComments);
	}

	/**
	 * Get ApraiserComments.
	 * 
	 * @return ApraiserComments
	 */
	public String getApraiserComments() {
		return (String) get_Value(COLUMNNAME_ApraiserComments);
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
	 * Set Name.
	 * 
	 * @param Name Alphanumeric identifier of the entity
	 */
	public void setName(String Name) {
		set_Value(COLUMNNAME_Name, Name);
	}

	/**
	 * Get Name.
	 * 
	 * @return Alphanumeric identifier of the entity
	 */
	public String getName() {
		return (String) get_Value(COLUMNNAME_Name);
	}

	/**
	 * Get Record ID/ColumnName
	 * 
	 * @return ID/ColumnName pair
	 */
	public KeyNamePair getKeyNamePair() {
		return new KeyNamePair(get_ID(), getName());
	}

	/**
	 * Set SelfComments.
	 * 
	 * @param SelfComments SelfComments
	 */
	public void setSelfComments(String SelfComments) {
		set_Value(COLUMNNAME_SelfComments, SelfComments);
	}

	/**
	 * Get SelfComments.
	 * 
	 * @return SelfComments
	 */
	public String getSelfComments() {
		return (String) get_Value(COLUMNNAME_SelfComments);
	}

	public I_T_KPIB_Competence getT_KPIB_Competence() throws RuntimeException {
		return (I_T_KPIB_Competence) MTable.get(getCtx(), I_T_KPIB_Competence.Table_ID).getPO(getT_KPIB_Competence_ID(),
				get_TrxName());
	}

	/**
	 * Set T_KPIB_Competence.
	 * 
	 * @param T_KPIB_Competence_ID T_KPIB_Competence
	 */
	public void setT_KPIB_Competence_ID(int T_KPIB_Competence_ID) {
		if (T_KPIB_Competence_ID < 1)
			set_Value(COLUMNNAME_T_KPIB_Competence_ID, null);
		else
			set_Value(COLUMNNAME_T_KPIB_Competence_ID, Integer.valueOf(T_KPIB_Competence_ID));
	}

	/**
	 * Get T_KPIB_Competence.
	 * 
	 * @return T_KPIB_Competence
	 */
	public int getT_KPIB_Competence_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_KPIB_Competence_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set T_KPIB_CompetencyScore.
	 * 
	 * @param T_KPIB_CompetencyScore_ID T_KPIB_CompetencyScore
	 */
	public void setT_KPIB_CompetencyScore_ID(int T_KPIB_CompetencyScore_ID) {
		if (T_KPIB_CompetencyScore_ID < 1)
			set_ValueNoCheck(COLUMNNAME_T_KPIB_CompetencyScore_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_T_KPIB_CompetencyScore_ID, Integer.valueOf(T_KPIB_CompetencyScore_ID));
	}

	/**
	 * Get T_KPIB_CompetencyScore.
	 * 
	 * @return T_KPIB_CompetencyScore
	 */
	public int getT_KPIB_CompetencyScore_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_KPIB_CompetencyScore_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set T_KPIB_CompetencyScore_UU.
	 * 
	 * @param T_KPIB_CompetencyScore_UU T_KPIB_CompetencyScore_UU
	 */
	public void setT_KPIB_CompetencyScore_UU(String T_KPIB_CompetencyScore_UU) {
		set_Value(COLUMNNAME_T_KPIB_CompetencyScore_UU, T_KPIB_CompetencyScore_UU);
	}

	/**
	 * Get T_KPIB_CompetencyScore_UU.
	 * 
	 * @return T_KPIB_CompetencyScore_UU
	 */
	public String getT_KPIB_CompetencyScore_UU() {
		return (String) get_Value(COLUMNNAME_T_KPIB_CompetencyScore_UU);
	}

	public I_T_KPIBehaviour getT_KPIBehaviour() throws RuntimeException {
		return (I_T_KPIBehaviour) MTable.get(getCtx(), I_T_KPIBehaviour.Table_ID).getPO(getT_KPIBehaviour_ID(),
				get_TrxName());
	}

	/**
	 * Set Behavioral Performance (HRM).
	 * 
	 * @param T_KPIBehaviour_ID Behavioral Performance (HRM)
	 */
	public void setT_KPIBehaviour_ID(int T_KPIBehaviour_ID) {
		if (T_KPIBehaviour_ID < 1)
			set_Value(COLUMNNAME_T_KPIBehaviour_ID, null);
		else
			set_Value(COLUMNNAME_T_KPIBehaviour_ID, Integer.valueOf(T_KPIBehaviour_ID));
	}

	/**
	 * Get Behavioral Performance (HRM).
	 * 
	 * @return Behavioral Performance (HRM)
	 */
	public int getT_KPIBehaviour_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_KPIBehaviour_ID);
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

	/**
	 * Set selfRating1.
	 * 
	 * @param selfRating1 selfRating1
	 */
	public void setselfRating1(BigDecimal selfRating1) {
		set_Value(COLUMNNAME_selfRating1, selfRating1);
	}

	/**
	 * Get selfRating1.
	 * 
	 * @return selfRating1
	 */
	public BigDecimal getselfRating1() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_selfRating1);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	//
	public static final String COLUMNNAME_ReviewerRating = "ReviewerRating";
	public void setReviewerRating(BigDecimal ReviewerRating) {
		set_Value(COLUMNNAME_ReviewerRating, ReviewerRating);
	}
	public BigDecimal getReviewerRating() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_ReviewerRating);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	//
	public static final String COLUMNNAME_ReviewerMark = "ReviewerMark";
	public void setReviewerMark(BigDecimal ReviewerMark) {
		set_Value(COLUMNNAME_ReviewerMark, ReviewerMark);
	}
	public BigDecimal getReviewerMark() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_ReviewerMark);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//
	public static final String COLUMNNAME_ReviewerComments = "ReviewerComments";
	public void setReviewerComments(String ReviewerComments) {
		set_Value(COLUMNNAME_ReviewerComments, ReviewerComments);
	}
	public String getReviewerComments() {
		return (String) get_Value(COLUMNNAME_ReviewerComments);
	}
	//
	
	//
}