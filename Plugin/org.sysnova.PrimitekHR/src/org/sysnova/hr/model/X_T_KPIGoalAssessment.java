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
 * Generated Model for T_KPIGoalAssessment
 * 
 * @author iDempiere (generated)
 * @version Release 12 - $Id$
 */
@org.adempiere.base.Model(table = "T_KPIGoalAssessment")
public class X_T_KPIGoalAssessment extends PO implements I_T_KPIGoalAssessment, I_Persistent {

	/**
	 *
	 */
	private static final long serialVersionUID = 20250831L;

	/** Standard Constructor */
	public X_T_KPIGoalAssessment(Properties ctx, int T_KPIGoalAssessment_ID, String trxName) {
		super(ctx, T_KPIGoalAssessment_ID, trxName);
		/**
		 * if (T_KPIGoalAssessment_ID == 0) { setIsRatingAllow (false); // N setName
		 * (null); setT_KPIGoalAssessment_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIGoalAssessment(Properties ctx, int T_KPIGoalAssessment_ID, String trxName, String... virtualColumns) {
		super(ctx, T_KPIGoalAssessment_ID, trxName, virtualColumns);
		/**
		 * if (T_KPIGoalAssessment_ID == 0) { setIsRatingAllow (false); // N setName
		 * (null); setT_KPIGoalAssessment_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIGoalAssessment(Properties ctx, String T_KPIGoalAssessment_UU, String trxName) {
		super(ctx, T_KPIGoalAssessment_UU, trxName);
		/**
		 * if (T_KPIGoalAssessment_UU == null) { setIsRatingAllow (false); // N setName
		 * (null); setT_KPIGoalAssessment_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIGoalAssessment(Properties ctx, String T_KPIGoalAssessment_UU, String trxName,
			String... virtualColumns) {
		super(ctx, T_KPIGoalAssessment_UU, trxName, virtualColumns);
		/**
		 * if (T_KPIGoalAssessment_UU == null) { setIsRatingAllow (false); // N setName
		 * (null); setT_KPIGoalAssessment_ID (0); setValue (null); }
		 */
	}

	/** Load Constructor */
	public X_T_KPIGoalAssessment(Properties ctx, ResultSet rs, String trxName) {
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
		StringBuilder sb = new StringBuilder("X_T_KPIGoalAssessment[").append(get_ID()).append(",Name=")
				.append(getName()).append("]");
		return sb.toString();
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
	 * Set ApraiserComments_1.
	 * 
	 * @param ApraiserComments_1 ApraiserComments_1
	 */
	public void setApraiserComments_1(String ApraiserComments_1) {
		set_Value(COLUMNNAME_ApraiserComments_1, ApraiserComments_1);
	}

	/**
	 * Get ApraiserComments_1.
	 * 
	 * @return ApraiserComments_1
	 */
	public String getApraiserComments_1() {
		return (String) get_Value(COLUMNNAME_ApraiserComments_1);
	}

	/** F= Does not Meet Expectation = 0 */
	public static final String APRAISERRATING_FEqDoesNotMeetExpectation = "0";
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APRAISERRATING_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APRAISERRATING_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APRAISERRATING_CEqMeetsExpectationsME = "3";
	/** B=Fully Meet Expectations = 4 */
	public static final String APRAISERRATING_BEqFullyMeetExpectations = "4";
	/** A=Exceeds Expectations = 5 */
	public static final String APRAISERRATING_AEqExceedsExpectations = "5";

	/**
	 * Set ApraiserRating.
	 * 
	 * @param ApraiserRating ApraiserRating
	 */
	public void setApraiserRating(String ApraiserRating) {

		set_Value(COLUMNNAME_ApraiserRating, ApraiserRating);
	}

	/**
	 * Get ApraiserRating.
	 * 
	 * @return ApraiserRating
	 */
	public String getApraiserRating() {
		return (String) get_Value(COLUMNNAME_ApraiserRating);
	}

	/** F= Does not Meet Expectation = 0 */
	public static final String APRAISERRATING_1_FEqDoesNotMeetExpectation = "0";
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APRAISERRATING_1_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APRAISERRATING_1_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APRAISERRATING_1_CEqMeetsExpectationsME = "3";
	/** B=Fully Meet Expectations = 4 */
	public static final String APRAISERRATING_1_BEqFullyMeetExpectations = "4";
	/** A=Exceeds Expectations = 5 */
	public static final String APRAISERRATING_1_AEqExceedsExpectations = "5";

	/**
	 * Set ApraiserRating_1.
	 * 
	 * @param ApraiserRating_1 ApraiserRating_1
	 */
	public void setApraiserRating_1(String ApraiserRating_1) {

		set_Value(COLUMNNAME_ApraiserRating_1, ApraiserRating_1);
	}

	/**
	 * Get ApraiserRating_1.
	 * 
	 * @return ApraiserRating_1
	 */
	public String getApraiserRating_1() {
		return (String) get_Value(COLUMNNAME_ApraiserRating_1);
	}

	/**
	 * Set Criteria.
	 * 
	 * @param Criteria Criteria
	 */
	public void setCriteria(String Criteria) {
		set_Value(COLUMNNAME_Criteria, Criteria);
	}

	/**
	 * Get Criteria.
	 * 
	 * @return Criteria
	 */
	public String getCriteria() {
		return (String) get_Value(COLUMNNAME_Criteria);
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
	 * Set IsRatingAllow.
	 * 
	 * @param IsRatingAllow IsRatingAllow
	 */
	public void setIsRatingAllow(boolean IsRatingAllow) {
		set_Value(COLUMNNAME_IsRatingAllow, Boolean.valueOf(IsRatingAllow));
	}

	/**
	 * Get IsRatingAllow.
	 * 
	 * @return IsRatingAllow
	 */
	public boolean isRatingAllow() {
		Object oo = get_Value(COLUMNNAME_IsRatingAllow);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Mark.
	 * 
	 * @param Mark Mark
	 */
	public void setMark(BigDecimal Mark) {
		set_Value(COLUMNNAME_Mark, Mark);
	}

	/**
	 * Get Mark.
	 * 
	 * @return Mark
	 */
	public BigDecimal getMark() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Mark);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Mark_1.
	 * 
	 * @param Mark_1 Mark_1
	 */
	public void setMark_1(BigDecimal Mark_1) {
		set_Value(COLUMNNAME_Mark_1, Mark_1);
	}

	/**
	 * Get Mark_1.
	 * 
	 * @return Mark_1
	 */
	public BigDecimal getMark_1() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Mark_1);
		if (bd == null)
			return Env.ZERO;
		return bd;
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

	/**
	 * Set SelfComments_1.
	 * 
	 * @param SelfComments_1 SelfComments_1
	 */
	public void setSelfComments_1(String SelfComments_1) {
		set_Value(COLUMNNAME_SelfComments_1, SelfComments_1);
	}

	/**
	 * Get SelfComments_1.
	 * 
	 * @return SelfComments_1
	 */
	public String getSelfComments_1() {
		return (String) get_Value(COLUMNNAME_SelfComments_1);
	}

	/** F= Does not Meet Expectation = 0 */
	public static final String SELFRATING_FEqDoesNotMeetExpectation = "0";
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING_CEqMeetsExpectationsME = "3";
	/** B=Fully Meet Expectations = 4 */
	public static final String SELFRATING_BEqFullyMeetExpectations = "4";
	/** A=Exceeds Expectations = 5 */
	public static final String SELFRATING_AEqExceedsExpectations = "5";

	/**
	 * Set SelfRating.
	 * 
	 * @param SelfRating SelfRating
	 */
	public void setSelfRating(String SelfRating) {

		set_Value(COLUMNNAME_SelfRating, SelfRating);
	}

	/**
	 * Get SelfRating.
	 * 
	 * @return SelfRating
	 */
	public String getSelfRating() {
		return (String) get_Value(COLUMNNAME_SelfRating);
	}

	/** F= Does not Meet Expectation = 0 */
	public static final String SELFRATING_1_FEqDoesNotMeetExpectation = "0";
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING_1_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING_1_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING_1_CEqMeetsExpectationsME = "3";
	/** B=Fully Meet Expectations = 4 */
	public static final String SELFRATING_1_BEqFullyMeetExpectations = "4";
	/** A=Exceeds Expectations = 5 */
	public static final String SELFRATING_1_AEqExceedsExpectations = "5";

	/**
	 * Set SelfRating_1.
	 * 
	 * @param SelfRating_1 SelfRating_1
	 */
	public void setSelfRating_1(String SelfRating_1) {

		set_Value(COLUMNNAME_SelfRating_1, SelfRating_1);
	}

	/**
	 * Get SelfRating_1.
	 * 
	 * @return SelfRating_1
	 */
	public String getSelfRating_1() {
		return (String) get_Value(COLUMNNAME_SelfRating_1);
	}

	/**
	 * Set T_KPIGoalAssessment.
	 * 
	 * @param T_KPIGoalAssessment_ID T_KPIGoalAssessment
	 */
	public void setT_KPIGoalAssessment_ID(int T_KPIGoalAssessment_ID) {
		if (T_KPIGoalAssessment_ID < 1)
			set_ValueNoCheck(COLUMNNAME_T_KPIGoalAssessment_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_T_KPIGoalAssessment_ID, Integer.valueOf(T_KPIGoalAssessment_ID));
	}

	/**
	 * Get T_KPIGoalAssessment.
	 * 
	 * @return T_KPIGoalAssessment
	 */
	public int getT_KPIGoalAssessment_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_KPIGoalAssessment_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set T_KPIGoalAssessment_UU.
	 * 
	 * @param T_KPIGoalAssessment_UU T_KPIGoalAssessment_UU
	 */
	public void setT_KPIGoalAssessment_UU(String T_KPIGoalAssessment_UU) {
		set_Value(COLUMNNAME_T_KPIGoalAssessment_UU, T_KPIGoalAssessment_UU);
	}

	/**
	 * Get T_KPIGoalAssessment_UU.
	 * 
	 * @return T_KPIGoalAssessment_UU
	 */
	public String getT_KPIGoalAssessment_UU() {
		return (String) get_Value(COLUMNNAME_T_KPIGoalAssessment_UU);
	}

	public I_T_KPIKeyArea getT_KPIKeyArea() throws RuntimeException {
		return (I_T_KPIKeyArea) MTable.get(getCtx(), I_T_KPIKeyArea.Table_ID).getPO(getT_KPIKeyArea_ID(),
				get_TrxName());
	}

	/**
	 * Set T_KPIKeyArea.
	 * 
	 * @param T_KPIKeyArea_ID T_KPIKeyArea
	 */
	public void setT_KPIKeyArea_ID(int T_KPIKeyArea_ID) {
		if (T_KPIKeyArea_ID < 1)
			set_Value(COLUMNNAME_T_KPIKeyArea_ID, null);
		else
			set_Value(COLUMNNAME_T_KPIKeyArea_ID, Integer.valueOf(T_KPIKeyArea_ID));
	}

	/**
	 * Get T_KPIKeyArea.
	 * 
	 * @return T_KPIKeyArea
	 */
	public int getT_KPIKeyArea_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_KPIKeyArea_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Target.
	 * 
	 * @param Target Target tenant
	 */
	public void setTarget(String Target) {
		set_Value(COLUMNNAME_Target, Target);
	}

	/**
	 * Get Target.
	 * 
	 * @return Target tenant
	 */
	public String getTarget() {
		return (String) get_Value(COLUMNNAME_Target);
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
	 * Set Weight.
	 * 
	 * @param Weight Weight of a product
	 */
	public void setWeight(BigDecimal Weight) {
		set_Value(COLUMNNAME_Weight, Weight);
	}

	/**
	 * Get Weight.
	 * 
	 * @return Weight of a product
	 */
	public BigDecimal getWeight() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Weight);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	//
	public static final String COLUMNNAME_Percent = "Percent";

	public void setPercent(BigDecimal Percent) {
		set_Value(COLUMNNAME_Percent, Percent);
	}

	public BigDecimal getPercent() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Percent);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	//
	public static final String COLUMNNAME_ReviewerRating = "ReviewerRating";

	public void setReviewerRating(String ReviewerRating) {
		set_Value(COLUMNNAME_ReviewerRating, ReviewerRating);
	}

	public String getReviewerRating() {
		return (String) get_Value(COLUMNNAME_ReviewerRating);
	}

	//
	public static final String COLUMNNAME_ReviewerMark = "ReviewerMark";

	/**
	 * Set ReviewerMark.
	 * 
	 * @param ReviewerMark ReviewerMark
	 */
	public void setReviewerMark(BigDecimal ReviewerMark) {
		set_Value(COLUMNNAME_ReviewerMark, ReviewerMark);
	}

	/**
	 * Get ReviewerMark.
	 * 
	 * @return ReviewerMark
	 */
	public BigDecimal getReviewerMark() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_ReviewerMark);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//
	public static final String COLUMNNAME_ReviewerComments = "ReviewerComments";
	public void setReviewerComments (String ReviewerComments)
	{
		set_Value (COLUMNNAME_ReviewerComments, ReviewerComments);
	}

	/** Get ReviewerComments.
		@return ReviewerComments	  */
	public String getReviewerComments () 
	{
		return (String)get_Value(COLUMNNAME_ReviewerComments);
	}
	//
	public static final String COLUMNNAME_Score = "Score";
	public void setScore(BigDecimal Score) {
		set_Value(COLUMNNAME_Score, Score);
	}
	public BigDecimal getScore() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Score);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//
	public static final String COLUMNNAME_Percentage = "Percentage";
	public void setPercentage (BigDecimal Percentage)
	{
		set_Value (COLUMNNAME_Percentage, Percentage);
	}
	public BigDecimal getPercentage()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Percentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//
	
}