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
package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_KPIGoalAssessment
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_T_KPIGoalAssessment 
{

    /** TableName=T_KPIGoalAssessment */
    public static final String Table_Name = "T_KPIGoalAssessment";

    /** AD_Table_ID=1000144 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name ApraiserComments */
    public static final String COLUMNNAME_ApraiserComments = "ApraiserComments";

	/** Set ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments);

	/** Get ApraiserComments	  */
	public String getApraiserComments();

    /** Column name ApraiserComments_1 */
    public static final String COLUMNNAME_ApraiserComments_1 = "ApraiserComments_1";

	/** Set ApraiserComments_1	  */
	public void setApraiserComments_1 (String ApraiserComments_1);

	/** Get ApraiserComments_1	  */
	public String getApraiserComments_1();

    /** Column name ApraiserRating */
    public static final String COLUMNNAME_ApraiserRating = "ApraiserRating";

	/** Set ApraiserRating	  */
	public void setApraiserRating (String ApraiserRating);

	/** Get ApraiserRating	  */
	public String getApraiserRating();

    /** Column name ApraiserRating_1 */
    public static final String COLUMNNAME_ApraiserRating_1 = "ApraiserRating_1";

	/** Set ApraiserRating_1	  */
	public void setApraiserRating_1 (String ApraiserRating_1);

	/** Get ApraiserRating_1	  */
	public String getApraiserRating_1();

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name Criteria */
    public static final String COLUMNNAME_Criteria = "Criteria";

	/** Set Criteria	  */
	public void setCriteria (String Criteria);

	/** Get Criteria	  */
	public String getCriteria();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name IsRatingAllow */
    public static final String COLUMNNAME_IsRatingAllow = "IsRatingAllow";

	/** Set IsRatingAllow	  */
	public void setIsRatingAllow (boolean IsRatingAllow);

	/** Get IsRatingAllow	  */
	public boolean isRatingAllow();

    /** Column name Mark */
    public static final String COLUMNNAME_Mark = "Mark";

	/** Set Mark	  */
	public void setMark (BigDecimal Mark);

	/** Get Mark	  */
	public BigDecimal getMark();

    /** Column name Mark_1 */
    public static final String COLUMNNAME_Mark_1 = "Mark_1";

	/** Set Mark_1	  */
	public void setMark_1 (BigDecimal Mark_1);

	/** Get Mark_1	  */
	public BigDecimal getMark_1();

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name SelfComments */
    public static final String COLUMNNAME_SelfComments = "SelfComments";

	/** Set SelfComments	  */
	public void setSelfComments (String SelfComments);

	/** Get SelfComments	  */
	public String getSelfComments();

    /** Column name SelfComments_1 */
    public static final String COLUMNNAME_SelfComments_1 = "SelfComments_1";

	/** Set SelfComments_1	  */
	public void setSelfComments_1 (String SelfComments_1);

	/** Get SelfComments_1	  */
	public String getSelfComments_1();

    /** Column name SelfRating */
    public static final String COLUMNNAME_SelfRating = "SelfRating";

	/** Set SelfRating	  */
	public void setSelfRating (String SelfRating);

	/** Get SelfRating	  */
	public String getSelfRating();

    /** Column name SelfRating_1 */
    public static final String COLUMNNAME_SelfRating_1 = "SelfRating_1";

	/** Set SelfRating_1	  */
	public void setSelfRating_1 (String SelfRating_1);

	/** Get SelfRating_1	  */
	public String getSelfRating_1();

    /** Column name T_KPIGoalAssessment_ID */
    public static final String COLUMNNAME_T_KPIGoalAssessment_ID = "T_KPIGoalAssessment_ID";

	/** Set T_KPIGoalAssessment	  */
	public void setT_KPIGoalAssessment_ID (int T_KPIGoalAssessment_ID);

	/** Get T_KPIGoalAssessment	  */
	public int getT_KPIGoalAssessment_ID();

    /** Column name T_KPIGoalAssessment_UU */
    public static final String COLUMNNAME_T_KPIGoalAssessment_UU = "T_KPIGoalAssessment_UU";

	/** Set T_KPIGoalAssessment_UU	  */
	public void setT_KPIGoalAssessment_UU (String T_KPIGoalAssessment_UU);

	/** Get T_KPIGoalAssessment_UU	  */
	public String getT_KPIGoalAssessment_UU();

    /** Column name T_KPIKeyArea_ID */
    public static final String COLUMNNAME_T_KPIKeyArea_ID = "T_KPIKeyArea_ID";

	/** Set T_KPIKeyArea	  */
	public void setT_KPIKeyArea_ID (int T_KPIKeyArea_ID);

	/** Get T_KPIKeyArea	  */
	public int getT_KPIKeyArea_ID();

	public I_T_KPIKeyArea getT_KPIKeyArea() throws RuntimeException;

    /** Column name Target */
    public static final String COLUMNNAME_Target = "Target";

	/** Set Target.
	  * Target tenant
	  */
	public void setTarget (String Target);

	/** Get Target.
	  * Target tenant
	  */
	public String getTarget();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();

    /** Column name Weight */
    public static final String COLUMNNAME_Weight = "Weight";

	/** Set Weight.
	  * Weight of a product
	  */
	public void setWeight (BigDecimal Weight);

	/** Get Weight.
	  * Weight of a product
	  */
	public BigDecimal getWeight();
}
