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

/** Generated Interface for T_KPIB_CompetencyScore
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_T_KPIB_CompetencyScore 
{

    /** TableName=T_KPIB_CompetencyScore */
    public static final String Table_Name = "T_KPIB_CompetencyScore";

    /** AD_Table_ID=1000146 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Client.
	  * Client/Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getAD_Org_ID();

    /** Column name AppraiserRating1 */
    public static final String COLUMNNAME_AppraiserRating1 = "AppraiserRating1";

	/** Set AppraiserRating1	  */
	public void setAppraiserRating1 (BigDecimal AppraiserRating1);

	/** Get AppraiserRating1	  */
	public BigDecimal getAppraiserRating1();

    /** Column name ApraiserComments */
    public static final String COLUMNNAME_ApraiserComments = "ApraiserComments";

	/** Set ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments);

	/** Get ApraiserComments	  */
	public String getApraiserComments();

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

    /** Column name T_KPIB_Competence_ID */
    public static final String COLUMNNAME_T_KPIB_Competence_ID = "T_KPIB_Competence_ID";

	/** Set T_KPIB_Competence	  */
	public void setT_KPIB_Competence_ID (int T_KPIB_Competence_ID);

	/** Get T_KPIB_Competence	  */
	public int getT_KPIB_Competence_ID();

	public I_T_KPIB_Competence getT_KPIB_Competence() throws RuntimeException;

    /** Column name T_KPIB_CompetencyScore_ID */
    public static final String COLUMNNAME_T_KPIB_CompetencyScore_ID = "T_KPIB_CompetencyScore_ID";

	/** Set T_KPIB_CompetencyScore	  */
	public void setT_KPIB_CompetencyScore_ID (int T_KPIB_CompetencyScore_ID);

	/** Get T_KPIB_CompetencyScore	  */
	public int getT_KPIB_CompetencyScore_ID();

    /** Column name T_KPIB_CompetencyScore_UU */
    public static final String COLUMNNAME_T_KPIB_CompetencyScore_UU = "T_KPIB_CompetencyScore_UU";

	/** Set T_KPIB_CompetencyScore_UU	  */
	public void setT_KPIB_CompetencyScore_UU (String T_KPIB_CompetencyScore_UU);

	/** Get T_KPIB_CompetencyScore_UU	  */
	public String getT_KPIB_CompetencyScore_UU();

    /** Column name T_KPIBehaviour_ID */
    public static final String COLUMNNAME_T_KPIBehaviour_ID = "T_KPIBehaviour_ID";

	/** Set Behavioral Performance (HRM)	  */
	public void setT_KPIBehaviour_ID (int T_KPIBehaviour_ID);

	/** Get Behavioral Performance (HRM)	  */
	public int getT_KPIBehaviour_ID();

	public I_T_KPIBehaviour getT_KPIBehaviour() throws RuntimeException;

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

    /** Column name selfRating1 */
    public static final String COLUMNNAME_selfRating1 = "selfRating1";

	/** Set selfRating1	  */
	public void setselfRating1 (BigDecimal selfRating1);

	/** Get selfRating1	  */
	public BigDecimal getselfRating1();
}
