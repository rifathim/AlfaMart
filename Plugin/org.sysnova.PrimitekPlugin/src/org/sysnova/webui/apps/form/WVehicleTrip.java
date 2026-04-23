/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/

/**
 * 	WVehicleTrip
 *  This class represents the vehicle Trip Form 
 *
 * 
 * 
 * @author	Masud @Sysnova.com
 * @date	May 02 , 2011
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.logging.Level;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.Dialog;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.X_Vehicle_Trip;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

/*
 * 
 * This Form is 
 * @author 
 */
public class WVehicleTrip extends CustomViewFormFactory implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private CustomForm form = new CustomForm();
	private int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WVehicleTrip.class);
	
	/** Alternative Group Lists		*/
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Groupbox grpSelectionPanel1 = new Groupbox(); //Header
	private Panel parameterPanel = new Panel();
	
	private Grid thirdPartyLayout = new Grid(); //third party grid
	private Rows tpRows = thirdPartyLayout.newRows();
	private Row tpRow = null;
	
	private Groupbox grpSelectionPanel = new Groupbox(); //start 
	private Panel parameterPanel1 = new Panel();
	
	private Groupbox grpSelectionPanel2 = new Groupbox(); //End
	private Panel parameterPanel2 = new Panel();
	
	private Grid thirdPartyEndLayout = new Grid(); //third party End Trip grid
	private Rows tpEndRows = thirdPartyEndLayout.newRows();
	private Row tpEndRow = null;
	
	// header
	private Label orgLabel = new Label("Organization");
	private Label orgField = new Label();
	
	private Label isInTime = new Label("Time");
	private Listbox timeField = new Listbox();
	
	private Label vehicleLabel = new Label("Vehicle ID");
	private WTableDirEditor vehicleSearch = null;
	
	private Radiogroup cityType = new Radiogroup();
	
	private Checkbox isThirdParty = new Checkbox();
	
	private Checkbox isCashParty = new Checkbox();
	
	private Label customerLabel = new Label("Customer Name");
	private WTableDirEditor customerSearch = null;
	
	private Label cashCustomerLabel = new Label("Cash Customer Name");
	private Textbox customerBox = new Textbox();

	
	// For start trip	
	private Label driverLabel = new Label("Driver");
	private WTableDirEditor driverSearch = null;
	
	private Label driverNameLabel = new Label("Third Party Driver");
	private Textbox driverNameField = new Textbox();
	
	private Label helperLabel = new Label("Helper");
	private WTableDirEditor helperSearch = null;
	
	private Label helperNameLabel = new Label("Third Party Helper");
	private Textbox helperNameField = new Textbox();
	
	private Label dateLabel = new Label("Start Date and Time");
	private WDatetimeEditor dateTimeField = new WDatetimeEditor();

	private Label tripLabel = new Label("Trip");
	private WNumberEditor tripField = new WNumberEditor();
	
	private Label odometerValueLabel = new Label("Start odometer value");
	private WNumberEditor odometerValueField = new WNumberEditor();
	
	private Label fuelInTankLabel = new Label("Tank Capacity ");
	private WNumberEditor fuelInTankField = new WNumberEditor();
	
	private Label acoilLabel = new Label("A/C OiL ");
	private WNumberEditor acoilValueField = new WNumberEditor();
	
	private Label fuelPumpLabel = new Label("Fuel Pump Party");
	private WTableDirEditor fuelPumpSearch = null;
	
	private Label startLocationLabel = new Label("Start Location");
	private Textbox startLocField1 = new Textbox();
	
	private Label endLocationLabel = new Label("Load/Unload Point");
	private Textbox endLocField1 = new Textbox();
	
	private Label prodLabel = new Label("Product");
	private WSearchEditor productSearch = null;
	
	private Label prodQtyLabel = new Label("Quantity");
	private WNumberEditor prodQtyField = new WNumberEditor();
	
	private Label gatePassLabel = new Label("Gate Pass No");
	private Textbox gatePassField = new Textbox();
	
	private Label lcLabel = new Label("LC Number");
	private WTableDirEditor lcField = null;
	
	private Label startDescLabel = new Label("Description");
	private Textbox des = new Textbox();
	
	
	// For end trip
	private Label endDateLabel = new Label("End Date and Time");
	private WDatetimeEditor endDateTimeField = new WDatetimeEditor();
	
	private Label endLocationLabel1 = new Label("Load/Unload Point");
	private Textbox endLocField = new Textbox();
	
	private Label tempLabel = new Label("A/C On");
	private Checkbox ctemp = new Checkbox();
	
	private Label mobilOKLabel = new Label("Engine Oil OK");
	private Checkbox cMobil = new Checkbox();
	
	private Label endOdometerValueLabel = new Label("End Odometer Value");
	private WNumberEditor endOdometerValueField = new WNumberEditor();
	
	private Label distCoveredLabel = new Label("Distance Covered (Km)");
	private WNumberEditor distCoveredField = new WNumberEditor();
	
	private Label fualRequiredLabel = new Label("Fuel Required");
	private WNumberEditor fualReqField = new WNumberEditor();
	
	private Label fuelAllocatedLabel = new Label("Fuel Allocated");
	private WNumberEditor fualallocField = new WNumberEditor();
	
	private Label fuelPurchasedLabel = new Label("Fuel Purchased");
	private WNumberEditor fuelPurchasedField = new WNumberEditor();
	
	private Label endFuelInTankLabel = new Label("Remaining Fuel(Tank)");
	private WNumberEditor endFuelInTankField = new WNumberEditor();
	
	private Label dmgQtyLabel = new Label("Product Damage Quantity");
	private WNumberEditor dmgQtyField = new WNumberEditor();
	
	private Label dmgEstimateLabel = new Label("Damage Value");
	private Textbox dmgEstimateField = new Textbox();
	
	private Label vehicleInspectionLabel = new Label("Vehicle Inspection");
	private Listbox vehicleInspectionField = new Listbox();

	private Label incpectedByLabel = new Label("Vehicle Inspected By");
	private WTableDirEditor inspectedBySearch = null;
	
	private Label rcvAmtLabel = new Label("Amount Received");
	private WNumberEditor rcvAmtField = new WNumberEditor();
	
	private Label endDescLabel = new Label("Description");
	private Textbox enddes = new Textbox();
	
	
    //////////////////////////////////////////////////////////////
	
	private int AD_Org_ID=0;
	private int AD_Client_ID = 0;
	private int vehicle_info_id=0;
	private int vehicle_tripID=0;
	private int customerID = 0;
	private int customerLocationID = 0;
	private int driverID = 0;
	private int helperID = 0;
	private int statusID=0;
	private int time_ID=0;
	private int M_Product_ID = 0;
	private int fuelPumpID = 0;
	private int lcID = 0;
	private int inspectedBy_ID = 0;
	private int charge_ID = 0;
	private int c_doctype_id = 0;
	
	private String city = "";
	private Boolean sTrip=false;
	private Boolean eTrip=false;

	private Trx trx = null;
	private String trxName="VHT";
	private Timestamp startDate =null;


	public WVehicleTrip(){

		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 int StatusID =getStatusID();
			 if(StatusID==1)
			 {	 
				 createSelectionPanel();
			 }
			 //	Center
			 form.appendChild(grpSelectionPanel1);
			 
			 form.appendChild(grpSelectionPanel);
			 grpSelectionPanel.setVisible(false);
				
			 form.appendChild(grpSelectionPanel2);
			 grpSelectionPanel2.setVisible(false);
			 
			 form.appendChild(confirmPanel);

			 confirmPanel.setEnabled("Ok", true);
			 confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception {
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		
		//  Date set to Current date and time
		dateTimeField.setValue(new Timestamp(System.currentTimeMillis()));
		endDateTimeField.setValue(new Timestamp(System.currentTimeMillis()));
		
		//Vehicle
		int AD_Column_ID = getAD_Column_ID("Vehicle_Trip","Vehicle_Info_ID");
		int AD_Reference_ID = getAD_Reference_ID("Vehicle_Trip","Vehicle_Info_ID");
		String ValidationCodeVcl  = " Vehicle_Info.isActive = 'Y'";
		MLookup lookupVcl = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "Vehicle_Info_ID", AD_Reference_ID, false, ValidationCodeVcl);
		vehicleSearch= new WTableDirEditor("Vehicle_Info_ID", true, false, true, lookupVcl);
		vehicleSearch.addValueChangeListener(this);
		
		//  Customer 
		AD_Column_ID = getAD_Column_ID("Vehicle_Trip","C_BPartnerCustomer_ID");
		AD_Reference_ID = 0;
		String ValidationCodeCm  = " C_BPartner.isActive = 'Y' AND (( C_BPartner.C_BP_Group_ID = "
				+ "(select C_BP_Group_ID from C_BP_Group Where name ilike '%Customer%' and AD_Client_ID = "+AD_Client_ID+" )) "
						+ "OR (isCustomer='Y')) ";
		MLookup lookupCm = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", AD_Reference_ID, false, ValidationCodeCm);
		customerSearch= new WTableDirEditor("C_BPartner_ID", true, false, true, lookupCm);
		customerSearch.addValueChangeListener(this);
		
		//  Driver 
		AD_Column_ID = getAD_Column_ID("Vehicle_Trip","C_BPartner_ID");
		AD_Reference_ID = 0;
		String ValidationCodeDv  = " C_BPartner.isActive = 'Y' AND C_BPartner.C_BP_Group_ID = "
				+ "(select C_BP_Group_ID from C_BP_Group Where name ilike '%Driver%') ";
		MLookup lookupDv = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", AD_Reference_ID, false, ValidationCodeDv);
		driverSearch= new WTableDirEditor("C_BPartner_ID", true, false, true, lookupDv);
		driverSearch.addValueChangeListener(this);
			
		//  Helper 
		AD_Column_ID = getAD_Column_ID("Vehicle_Trip","C_BPartnerHelper_ID");
		AD_Reference_ID = 0;
		String ValidationCodeHp  = " C_BPartner.isActive = 'Y' AND C_BPartner.C_BP_Group_ID = "
				+ "(select C_BP_Group_ID from C_BP_Group Where name ilike '%Helper%') ";
		MLookup lookupHp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", AD_Reference_ID, false, ValidationCodeHp);
		helperSearch= new WTableDirEditor("C_BPartner_ID", true, false, true, lookupHp);
		helperSearch.addValueChangeListener(this);
		
		//  Fuel Pump Party
		AD_Column_ID = getAD_Column_ID("Vehicle_Trip","C_BP_FuelPumpParty_ID");
		AD_Reference_ID = 0;
		String ValidationCodeFp  = " C_BPartner.isActive = 'Y' AND ((C_BPartner.C_BP_Group_ID = "
				+ "(select C_BP_Group_ID from C_BP_Group Where name ilike '%Supplier%' and AD_Client_ID = "+AD_Client_ID+" )) "
						+ "OR (isVendor='Y')) ";
		MLookup lookupFp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", AD_Reference_ID, false, ValidationCodeFp);
		fuelPumpSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, lookupFp);
		fuelPumpSearch.addValueChangeListener(this);
		
		// Vehicle Inspected By 
		AD_Column_ID = getAD_Column_ID("Vehicle_Trip","InspectedBy_ID");
		AD_Reference_ID = 0;
		String ValidationCodeIns  = " C_BPartner.isActive = 'Y' AND ((C_BPartner.C_BP_Group_ID = "
				+ "(select C_BP_Group_ID from C_BP_Group Where name ilike '%Employee%' and AD_Client_ID = "+AD_Client_ID+" )) "
						+ "OR (isEmployee='Y')) ";
		MLookup lookupIns = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", AD_Reference_ID, false, ValidationCodeIns);
		inspectedBySearch = new WTableDirEditor("C_BPartner_ID", true, false, true, lookupIns);
		inspectedBySearch.addValueChangeListener(this);
		
		//  Product
		MLookup lookupPd = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 1402, DisplayType.Search);		
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupPd);
		productSearch.addValueChangeListener(this);
		
		//Vehicle
		AD_Column_ID =getAD_Column_ID("Vehicle_Trip","T_LetterOfCredit_ID");
		String ValidationCodeLc  = " T_LetterOfCredit.isActive = 'Y'";
		MLookup lookupLc = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "T_LetterOfCredit_ID", 0, false, ValidationCodeLc);
		lcField = new WTableDirEditor("T_LetterOfCredit_ID", true, false, true, lookupLc);
		lcField.addValueChangeListener(this);
	
		int status_id=0;		 
		 if(AD_Org_ID!=0){
			status_id = 1;
		 }else{
			 Dialog.error(m_WindowNo, "Error", "Login with * org" );
			 return ;
			}		 
		 setStatusID(status_id);  
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel () {

		Grid parameterLayout = new Grid();
		
		grpSelectionPanel1.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		
		Rows rows = parameterLayout.newRows();		
		Row row1 = rows.newRow();
		row1.setStyle("border-width : 0.1px; background : #d7ecff");
		
		row1.appendCellChild(orgLabel,1);
		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		orgField.setValue(org.getName());
		row1.appendCellChild(orgField,1);
		orgField.setWidth("100%");
		
		row1.appendCellChild(isInTime,1);
		timeField.setRows(1);
		timeField.setMold("select");
		timeField.setName("time");
		KeyNamePair[] timePair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Start Trip"));
		list1.add(new KeyNamePair(2, "End Trip"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        timePair=retValue1;

		for (int i = 0; i < timePair.length; i++)
		{
			timeField.appendItem(timePair[i].getName(), timePair[i]);
		}
		row1.appendCellChild(timeField,1);
		timeField.addActionListener(this);
		timeField.addEventListener(Events.ON_SELECT, this);
		
		row1.appendCellChild(vehicleLabel,1);
		row1.appendCellChild(vehicleSearch.getComponent(),1);
		vehicleSearch.setReadWrite(false);
		ZKUpdateUtil.setHflex(vehicleSearch.getComponent(), "true");
		
		Radio inCity = new Radio("In City");
		Radio outCity = new Radio("Out City");
		cityType.appendChild(inCity);
		cityType.appendChild(outCity);
		row1.appendCellChild(cityType, 1);
		cityType.setDisabled(true);
		
		isThirdParty.setLabel("Third Party Trip");
		row1.appendCellChild(isThirdParty,1);
		isThirdParty.addActionListener(this);
		isThirdParty.setEnabled(false);
		
		/////////////////////// Third Party //////////////////////////////
		parameterPanel.appendChild(thirdPartyLayout);
		tpRow = tpRows.newRow();
		tpRow.setStyle("border-width:0.1px;background:#F0F8FF");
		tpRow.setVisible(false);
		
		isCashParty.setLabel("Cash Party");
		tpRow.appendCellChild(isCashParty,2);
		isCashParty.addActionListener(this);
		
		tpRow.appendCellChild(customerLabel, 1);
		tpRow.appendCellChild(customerSearch.getComponent(), 2);
		customerSearch.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(customerSearch.getComponent(),"100%");	
		
		tpRow.appendCellChild(cashCustomerLabel, 1);
		tpRow.appendCellChild(customerBox,2);
		customerBox.setWidth("80%");
		customerBox.setEnabled(false);
		
		/////////////////////// Start Trip ///////////////////////////////
		
		Caption caption = new Caption("Start Trip");
		grpSelectionPanel.appendChild(caption);
		
		Grid parameterLayout1 = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel1);
		parameterPanel1.setVisible(true);
		parameterLayout1.setHeight("100%");
		
		parameterPanel1.appendChild(parameterLayout1);
		parameterLayout1.setVisible(true);
		
		rows = parameterLayout1.newRows();		
		row1 = rows.newRow();
		row1.setStyle("border-width : 0.1px; background : #d7ecff");
		
		//driver		
		row1.appendCellChild(driverLabel);
		row1.appendCellChild(driverSearch.getComponent(), 1);
		driverSearch.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(driverSearch.getComponent(),"80%");	
		
		row1.appendCellChild(driverNameLabel,1);
		row1.appendCellChild(driverNameField,1);
		driverNameField.setWidth("90%");
		//end Driver
	
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
		
		//helper	
		row1.appendCellChild(helperLabel,1);
		row1.appendCellChild(helperSearch.getComponent(), 1);
		helperSearch.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(helperSearch.getComponent(),"80%");
		
		row1.appendCellChild(helperNameLabel,1);
		row1.appendCellChild(helperNameField,1);
		helperNameField.setWidth("90%");
		//end Helper
		
		row1 = rows.newRow();
		row1.setStyle("border-width : 0.1px; background : #d7ecff");
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateTimeField.getComponent(),1);
		
		row1.appendCellChild(tripLabel,1);
		row1.appendCellChild(tripField.getComponent(),1);

		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(odometerValueLabel,1);
		row1.appendCellChild(odometerValueField.getComponent(),1);
		odometerValueField.setValue(0.00);
		odometerValueField.setReadWrite(true);
		
		row1.appendCellChild(fuelInTankLabel,1);
		row1.appendCellChild(fuelInTankField.getComponent(),1);
		
		row1 = rows.newRow();
		row1.setStyle("border-width : 0.1px; background : #d7ecff");
		
		row1.appendCellChild(acoilLabel,1);
		row1.appendCellChild(acoilValueField.getComponent(),1);
		acoilValueField.setValue(0.00);
		
		row1.appendCellChild(fuelPumpLabel,1);
		row1.appendCellChild(fuelPumpSearch.getComponent(),1);
		ZKUpdateUtil.setWidth(fuelPumpSearch.getComponent(),"80%");
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(startLocationLabel,1);
		row1.appendCellChild(startLocField1,1);
		startLocField1.setWidth("90%");
		
		row1.appendCellChild(endLocationLabel,1);
		row1.appendCellChild(endLocField1,1);
		endLocField1.setWidth("90%");
		
		row1 = rows.newRow();
		row1.setStyle("border-width : 0.1px; background : #d7ecff");
		
		row1.appendCellChild(prodLabel,1);
		row1.appendCellChild(productSearch.getComponent(),1);
		ZKUpdateUtil.setWidth(productSearch.getComponent(),"80%");
		
		row1.appendCellChild(prodQtyLabel,1);
		row1.appendCellChild(prodQtyField.getComponent(),1);	
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
		
		gatePassField.setStyle("width:90%");
		row1.appendCellChild(gatePassLabel,1);
		row1.appendCellChild(gatePassField,1);

		row1.appendCellChild(lcLabel,1);
		row1.appendCellChild(lcField.getComponent(),1);
		ZKUpdateUtil.setWidth(lcField.getComponent(),"80%");
	
		////////
		Grid parameterLayout4 = new Grid();
		parameterLayout4.setHeight("100%");
		parameterLayout4.setVisible(true);
		parameterPanel1.appendChild(parameterLayout4);
		
		rows = parameterLayout4.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		des.setStyle("width:100%");
		des.setMultiline(true);
		row1.appendCellChild(startDescLabel,1);
		row1.appendCellChild(des,3);

		
		vehicleSearch.setReadWrite(false);
		driverSearch.setReadWrite(false);
		driverNameField.setEnabled(false);
		helperSearch.setReadWrite(false);
		helperNameField.setEnabled(false);
		dateTimeField.setReadWrite(false);
		tripField.setReadWrite(false);
		odometerValueField.setReadWrite(false);
		fuelInTankField.setReadWrite(false);
		acoilValueField.setReadWrite(false);
		fuelPumpSearch.setReadWrite(false);
		startLocField1.setEnabled(false);
		endLocField1.setEnabled(false);
		productSearch.setReadWrite(false);
		prodQtyField.setReadWrite(false);
		gatePassField.setEnabled(false);
		lcField.setReadWrite(false);
		des.setEnabled(false);
		
		///////////////////////////////// End Trip ///////////////////////////////
		
		Caption caption1 = new Caption("End Trip");
		grpSelectionPanel2.appendChild(caption1);
		
		Grid parameterLayout2 = new Grid();
		
		grpSelectionPanel2.appendChild(parameterPanel2);
		parameterPanel2.setVisible(true);
		parameterLayout2.setHeight("100%");
		
		parameterPanel2.appendChild(parameterLayout2);
		parameterLayout2.setVisible(true);
		rows = parameterLayout2.newRows();
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");		
		
		row1.appendCellChild(endDateLabel,1);
		row1.appendCellChild(endDateTimeField.getComponent(),1);
		endDateTimeField.setReadWrite(false);
		
		row1.appendCellChild(endLocationLabel1,1);
		/*
		KeyNamePair[] endLocKeyNamePair1 = getLocation();
		endLocField.setRows(1);
		endLocField.setMold("select");
		
		for (int i = 0; i < endLocKeyNamePair1.length; i++)
		{
			endLocField.appendItem(endLocKeyNamePair1[i].getName(), endLocKeyNamePair1[i]);
		}
		*/
		row1.appendCellChild(endLocField,1);
		endLocField.setWidth("100%");
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
		
		row1.appendCellChild(tempLabel,1);
		ctemp.setChecked(false);
		row1.appendCellChild(ctemp,1);
		
		row1.appendCellChild(mobilOKLabel,1);
		cMobil.setChecked(false);
		row1.appendCellChild(cMobil,1);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");	
		
		row1.appendCellChild(endOdometerValueLabel,1);
		row1.appendCellChild(endOdometerValueField.getComponent(),1);
		endOdometerValueField.setValue(0.00);
		endOdometerValueField.addValueChangeListener(this);
		
		row1.appendCellChild(distCoveredLabel,1);
		row1.appendCellChild(distCoveredField.getComponent(),1);
		distCoveredField.addValueChangeListener(this);
				
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
		
		row1.appendCellChild(fualRequiredLabel,1);
		row1.appendCellChild(fualReqField.getComponent(),1);
		fualReqField.setValue(0.00);
		fualReqField.setReadWrite(false);
		
		row1.appendCellChild(fuelAllocatedLabel,1);
		row1.appendCellChild(fualallocField.getComponent(),1);
		fualallocField.setValue(0.00);
		fualallocField.addValueChangeListener(this);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");	
		
		row1.appendCellChild(fuelPurchasedLabel,1);
		fuelPurchasedField.setValue("0.00");
		row1.appendCellChild(fuelPurchasedField.getComponent(),1);
		fuelPurchasedField.addValueChangeListener(this);
		
		row1.appendCellChild(endFuelInTankLabel,1);
		row1.appendCellChild(endFuelInTankField.getComponent(),1);
		//endFuelInTankField.setReadWrite(false);
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
		
		row1.appendCellChild(dmgQtyLabel,1);
		row1.appendCellChild(dmgQtyField.getComponent(),1);
		dmgQtyField.setValue(0.00);
		
		row1.appendCellChild(vehicleInspectionLabel);		
		vehicleInspectionField.setRows(1);
		vehicleInspectionField.setMold("select");
		vehicleInspectionField.setName("vehicleInspection");
		KeyNamePair[] vehicleInspectionPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Ok"));
		list.add(new KeyNamePair(2, "Minor Damage"));
		list.add(new KeyNamePair(3, "Major Damage"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        vehicleInspectionPair=retValue;

		for (int i = 0; i < vehicleInspectionPair.length; i++)
		{
			vehicleInspectionField.appendItem(vehicleInspectionPair[i].getName(), vehicleInspectionPair[i]);
		}
		row1.appendCellChild(vehicleInspectionField,1);
		vehicleInspectionField.addActionListener(this);
		vehicleInspectionField.addEventListener(Events.ON_SELECT, this);
		

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(dmgEstimateLabel,1);
		row1.appendCellChild(dmgEstimateField,1);
		
		row1.appendCellChild(incpectedByLabel,1);
		row1.appendCellChild(inspectedBySearch.getComponent(),1);

		////////////////////////
		parameterPanel2.appendChild(thirdPartyEndLayout);
		tpEndRow = tpEndRows.newRow();
		tpEndRow.setStyle("border-width:0.1px;background:#F0F8FF");
		tpEndRow.setVisible(false);
		
		tpEndRow.appendCellChild(rcvAmtLabel,1);
		tpEndRow.appendCellChild(rcvAmtField.getComponent(),3);
		
		//////////////
		Grid parameterLayout3 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel2.appendChild(parameterLayout3);
		rows = parameterLayout3.newRows();
		parameterLayout3.setVisible(true);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
		
		enddes.setStyle("width:100%");
		enddes.setMultiline(true);
		row1.appendCellChild(endDescLabel,1);
		row1.appendCellChild(enddes,3);
		
		
		///////////////////////////
		ctemp.setEnabled(false);
		cMobil.setEnabled(false);
		endDateTimeField.setReadWrite(false);
		endLocField.setVisible(false);
		endOdometerValueField.setReadWrite(false);
		endFuelInTankField.setReadWrite(false);
		dmgQtyField.setReadWrite(false);
		vehicleInspectionField.setEnabled(false);
		dmgEstimateField.setEnabled(false);
		fuelPurchasedField.setReadWrite(false);
		distCoveredField.setReadWrite(false);
		inspectedBySearch.setReadWrite(false);
		enddes.setEnabled(false);	
	    
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel
	
	
	public void valueChange (ValueChangeEvent e){
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (name.equals("Vehicle_Info_ID"))
		{
			clearText();
			if(value != null)
			{
				vehicle_info_id = ((Integer)value).intValue();
			}
			if(vehicle_info_id != 0)
			{
		
				ListItem listitemTimeField = timeField.getSelectedItem();
				Object timeFieldvalue =null;
				KeyNamePair timeFieldKeyNamePair = null;
				if ( listitemTimeField != null)
				{
					timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
					timeFieldvalue = timeFieldKeyNamePair.getKey();
					time_ID = Integer.valueOf( timeFieldvalue+"").intValue();
				}			
				if(time_ID==1)
				{
					sTrip = getProcessForStartTrip(vehicle_info_id,null);
					if(sTrip)
					{
					 Dialog.error(m_WindowNo, "Error", "Already there is one start trip entry for this vehicle. "
					 		+ "One end trip entry has to be given first." );
					 vehicle_tripID=0;
					 startTripDisable();
					}
					else
					{
						startTripEnable();
						BigDecimal cap = getvehicleCapacity(vehicle_info_id);
						BigDecimal odometerValue = getodometerValue(vehicle_info_id);
						if(odometerValue.signum()!=1)
							odometerValueField.setReadWrite(true);
						odometerValueField.setValue(odometerValue);
						fuelInTankField.setValue(cap);
						fuelInTankField.setReadWrite(false);
					}
				}
				if(time_ID==2)
				{
					eTrip=getVehicleTripID(vehicle_info_id,null);
					if(!eTrip)
					{
						Dialog.error(m_WindowNo, "Error", "There is no start trip entry for this vehicle.");
						vehicle_tripID=0;
						endTripDisable();
					}
					else
					{
						endLocField.setValue(getEndLocation());
						setThirdPartyInfo();
						
						endTripEnable();
						
						BigDecimal startOdmtrValue=Env.ZERO;
						startOdmtrValue=getStartOdometerValue(vehicle_info_id);
						
						//fualReqField
						if(startOdmtrValue.compareTo(Env.ZERO) > 0)
						{
							endOdometerValueField.setReadWrite(true);
							distCoveredField.setReadWrite(false);
							inspectedBySearch.setReadWrite(true);
						}
						else
						{
							endOdometerValueField.setReadWrite(false);
							distCoveredField.setReadWrite(true);
							inspectedBySearch.setReadWrite(true);
						}
						
						/*
						endLocField.removeAllItems();
						int endLocField_ID=getendtripOrg();
						KeyNamePair[] endLocKeyNamePair1 = getLocation();
						endLocField.setRows(1);
						endLocField.setMold("select");
						int select=0;
						for (int i = 0; i < endLocKeyNamePair1.length; i++)
						{
							endLocField.appendItem(endLocKeyNamePair1[i].getName(), endLocKeyNamePair1[i]);
							if(endLocKeyNamePair1[i].getKey() !=-1)
							{
								int endLocKeyNamePair_ID=endLocKeyNamePair1[i].getKey();
								if(endLocKeyNamePair_ID==endLocField_ID){
									select=i;
								}
							}
						}
						if(endLocKeyNamePair1!=null && endLocKeyNamePair1.length >1)
						{	
							endLocField.setSelectedIndex(select);
						}
						*/
						
					}
				}
			}
		}
		else if (name.equals("Number"))
		{
			BigDecimal startOdmtrValue=Env.ZERO;
			startOdmtrValue=getStartOdometerValue(vehicle_info_id);
			if(startOdmtrValue.compareTo(Env.ZERO) > 0)
			{
				BigDecimal distCovered=Env.ZERO;
				BigDecimal endOdmtr=Env.ZERO;
				endOdmtr=(BigDecimal)endOdometerValueField.getValue();

				distCovered=endOdmtr.subtract(startOdmtrValue);
				if(distCovered.signum()<= 0)
				{
					Dialog.error(m_WindowNo, "Distance covered Should be garter than Zero" +
							"<br> Start Odometer Value= " +endOdmtr.add(distCovered.abs())+
							"<br> So, End Odometer Value Should be Grated then "+endOdmtr.add(distCovered.abs()));
					distCoveredField.setValue("0.00");
					return;
				}
				distCoveredField.setValue(distCovered);
				
				BigDecimal KPLStandard=getKPLStandard(vehicle_info_id);
				if(KPLStandard.signum()< 1)
				{
					Dialog.info(m_WindowNo, "KPLStandard not Found For this Vehicle " +
							"<br> Or KPL Standard Should Be Grater then Zero");
					fualReqField.setValue("0");
					return;
				}
				BigDecimal FuelRequired = distCovered.divide(KPLStandard, 2, RoundingMode.HALF_UP);
				fualReqField.setValue(FuelRequired);
				
				/*
				if(time_ID==2){
					BigDecimal fuelbal=getfuelbal();
					BigDecimal fualalloc =(BigDecimal)fualallocField.getValue();
					if(fualalloc.compareTo(FuelRequired)==1){
						Dialog.info(m_WindowNo, "Allocated Fuel Qty is Greater than Required Fuel For this Trip. " +
								"<br> Please Check."
								+ "<br> Fuel Balance: "+fuelbal+" Ltr");
					}
					else if(fualalloc.compareTo(Env.ZERO)==1){
						//Dialog.info(m_WindowNo, " Fuel Balance: "+fuelbal+" Ltr");						
					}					
				}*/
			}
			else{
				BigDecimal KPLStandard=getKPLStandard(vehicle_info_id);
				if(KPLStandard.signum()< 1)
				{
					Dialog.info(m_WindowNo, "KPLStandard not Found For this Vehicle " +
							"<br> Or KPL Standard Should Be Grater then Zero");
					fualReqField.setValue("0");
					return;
				}
				BigDecimal distCovered=(BigDecimal)distCoveredField.getValue();
				if(distCovered.signum()>0){
					BigDecimal FuelRequired=distCovered.divide(KPLStandard, 2, RoundingMode.HALF_UP);
					fualReqField.setValue(FuelRequired);
				}
			}
		}
		if(source == fualallocField) {
			if(value != null) {
				BigDecimal fuelRequired = fualReqField.getValue();
				BigDecimal fuelAlloc = fualallocField.getValue();
				BigDecimal fuelPurchase = fuelPurchasedField.getValue();
				BigDecimal fuelRemaining = fuelAlloc.add(fuelPurchase).subtract(fuelRequired);
				endFuelInTankField.setValue(fuelRemaining);
			}
		}
		if(source == fuelPurchasedField) {
			if(value != null) {
				BigDecimal fuelRequired = fualReqField.getValue();
				BigDecimal fuelAlloc = fualallocField.getValue();
				BigDecimal fuelPurchase = fuelPurchasedField.getValue();
				BigDecimal fuelRemaining = fuelAlloc.add(fuelPurchase).subtract(fuelRequired);
				endFuelInTankField.setValue(fuelRemaining);
			}
		}
		else if(source == customerSearch)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				customerID = Integer.parseInt(value.toString());
			}
		}
		else if(source == driverSearch)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				driverID = Integer.parseInt(value.toString());
			}
		}
		else if(source == helperSearch)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				helperID = Integer.parseInt(value.toString());
			}
		}
		else if(source == fuelPumpSearch)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				fuelPumpID = Integer.parseInt(value.toString());
			}
		}
		else if(source == productSearch)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				M_Product_ID = Integer.parseInt(value.toString());
			}
		}
		else if(source == lcField)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				lcID = Integer.parseInt(value.toString());
			}
		}
		else if(source == inspectedBySearch)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				inspectedBy_ID = Integer.parseInt(value.toString());
			}
		}
	}	

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception {
		
		log.config(e.getName());
		Object source = e.getTarget();

		if(source == timeField){
			ListItem listitemTimeField = timeField.getSelectedItem();
			Object timeFieldvalue =null;
			KeyNamePair timeFieldKeyNamePair = null;
			if ( listitemTimeField != null)
			{
				timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
				timeFieldvalue= timeFieldKeyNamePair.getKey();
				time_ID=Integer.valueOf( timeFieldvalue+"").intValue();
			}
			
			if(time_ID== -1)
			{
				vehicleSearch.setReadWrite(false);
				grpSelectionPanel.setVisible(false);
				grpSelectionPanel2.setVisible(false);
				clearText();
				startTripDisable();
				endTripDisable();
			}
			
			if(time_ID==1)
			{
				vehicleSearch.setReadWrite(true);
				cityType.setDisabled(false);
				isThirdParty.setEnabled(true);
				grpSelectionPanel2.setVisible(false);
				grpSelectionPanel.setVisible(true);	
				clearText();

			}
			if(time_ID==2)
			{
				vehicleSearch.setReadWrite(true);
				cityType.setDisabled(true);
				tpRow.setVisible(false);
				isThirdParty.setEnabled(false);
				grpSelectionPanel.setVisible(false);
				grpSelectionPanel2.setVisible(true);
				startTripDisable();
				clearText();
				
				if(isThirdParty.isSelected())
				{
					tpEndRow.setVisible(true);
				} else {
					rcvAmtField.setValue(null);
					tpEndRow.setVisible(false);
				}
			}
		}
		else if (source == isThirdParty) {
			
			if(isThirdParty.isSelected()) {
				tpRow.setVisible(true);
				isCashParty.setSelected(false);
				isCashParty.setEnabled(true);
				customerSearch.setValue(null);
				customerSearch.setReadWrite(true);
				customerBox.setValue(null);
				customerBox.setEnabled(false);
				
				if(vehicle_info_id > 0) {
					driverSearch.setValue(null);
					driverSearch.setReadWrite(false);
					driverNameField.setValue(null);
					driverNameField.setEnabled(true);
					
					helperSearch.setValue(null);
					helperSearch.setReadWrite(false);
					helperNameField.setValue(null);
					helperNameField.setEnabled(true);
				}
				
				if(time_ID==2)
				{
					tpEndRow.setVisible(true);
					rcvAmtField.setReadWrite(true);
				} else {
					rcvAmtField.setValue(null);
					tpEndRow.setVisible(false);
				}
			} else {
				tpRow.setVisible(false);
				customerSearch.setValue(null);
				customerSearch.setReadWrite(false);
				customerBox.setValue(null);
				customerBox.setEnabled(false);
				
				if (vehicle_info_id > 0) {
					driverSearch.setValue(null);
					driverSearch.setReadWrite(true);
					driverNameField.setValue(null);
					driverNameField.setEnabled(false);
					
					helperSearch.setValue(null);
					helperSearch.setReadWrite(true);
					helperNameField.setValue(null);
					helperNameField.setEnabled(false);
				}
				
				rcvAmtField.setValue(null);
				tpEndRow.setVisible(false);
			}
		}
		else if (source == isCashParty) {
			if(isCashParty.isSelected()) {
				customerBox.setEnabled(true);
				customerSearch.setValue(null);
				customerSearch.setReadWrite(false);
			} else {
				customerSearch.setReadWrite(true);
				customerBox.setValue(null);
				customerBox.setEnabled(false);
			}
		}
		else if(source == vehicleInspectionField) {
			
			ListItem vehicleInspectionSelection=vehicleInspectionField.getSelectedItem();
			Object vehicleInspectionFieldvalue =null;
			KeyNamePair vehicleInspectionFieldKeyNamePair = null;
			int vehicleInspection_id=0;
			if (vehicleInspectionSelection != null)
			{
				vehicleInspectionFieldKeyNamePair  = (KeyNamePair)vehicleInspectionSelection.getValue();
				vehicleInspectionFieldvalue= vehicleInspectionFieldKeyNamePair.getKey();
				vehicleInspection_id=Integer.valueOf( vehicleInspectionFieldvalue+"").intValue();
				
				if((vehicleInspection_id == -1) ||(vehicleInspection_id == 1))
				{
					dmgEstimateField.setEnabled(false);
					
				}
				if((vehicleInspection_id == 2) ||(vehicleInspection_id == 3))
				{
					dmgEstimateField.setEnabled(true);
					
				}
			}
		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
	
			isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	
		else
		{			
			boolean OK = true;
			confirmPanel.setEnabled("Ok", OK);
		}
	}	//	actionPerformed
	
	
	private void startTripEnable(){
		
		parameterPanel1.setVisible(true);
		vehicleSearch.setReadWrite(true);
		
		cityType.setDisabled(false);
		isThirdParty.setEnabled(true);
		

		driverID=0;
		driverSearch.setValue(null);
		driverSearch.setReadWrite(true);
		
		driverNameField.setValue("");
		driverNameField.setEnabled(true);
		
		helperID=0;
		helperSearch.setValue(null);
		helperSearch.setReadWrite(true);
		
		helperNameField.setValue("");
		helperNameField.setEnabled(true);		
		
		dateTimeField.setValue(new Timestamp(System.currentTimeMillis()));
		dateTimeField.setReadWrite(true);
		tripField.setReadWrite(true);
		odometerValueField.setReadWrite(true);
		fuelInTankField.setReadWrite(true);
		acoilValueField.setValue("0.00");
		acoilValueField.setReadWrite(true);
		fuelPumpSearch.setReadWrite(true);
		startLocField1.setEnabled(true);
		endLocField1.setEnabled(true);
		productSearch.setValue(null);
		productSearch.setReadWrite(true);	
		prodQtyField.setValue("0");
		prodQtyField.setReadWrite(true);
		gatePassField.setValue("");
		gatePassField.setEnabled(true);
		lcField.setValue(null);
		lcField.setReadWrite(true);
		des.setEnabled(true);
		
		
		endDateTimeField.setReadWrite(false);
		endLocField.setVisible(false);
		ctemp.setEnabled(false);
		cMobil.setEnabled(false);
		endOdometerValueField.setReadWrite(false);
		distCoveredField.setReadWrite(false);
		fualReqField.setValue("0.00");
		fualReqField.setReadWrite(false);
		fualallocField.setReadWrite(false);
		fuelPurchasedField.setReadWrite(false);
		endFuelInTankField.setReadWrite(false);
		dmgQtyField.setReadWrite(false);
		dmgEstimateField.setEnabled(false);
		vehicleInspectionField.setEnabled(false);
		inspectedBySearch.setReadWrite(false);
		rcvAmtField.setValue(Env.ZERO);
		rcvAmtField.setReadWrite(false);
		enddes.setEnabled(false);
		
		if(isThirdParty.isSelected())
		{
			driverSearch.setValue(null);
			driverSearch.setReadWrite(false);
			driverNameField.setValue(null);
			driverNameField.setEnabled(true);
			
			helperSearch.setValue(null);
			helperSearch.setReadWrite(false);
			helperNameField.setValue(null);
			helperNameField.setEnabled(true);			
			
		} else {
			driverSearch.setValue(null);
			driverSearch.setReadWrite(true);
			driverNameField.setValue(null);
			driverNameField.setEnabled(false);
			
			helperSearch.setValue(null);
			helperSearch.setReadWrite(true);
			helperNameField.setValue(null);
			helperNameField.setEnabled(false);
		}
		
	}
	
	private void endTripEnable(){
		
		parameterPanel2.setVisible(true);
		
		cityType.setDisabled(true);
		isThirdParty.setEnabled(false);
		
		driverSearch.setReadWrite(false);
		helperSearch.setReadWrite(false);
		dateTimeField.setReadWrite(false);
		tripField.setReadWrite(false);
		odometerValueField.setReadWrite(false);
		fuelInTankField.setReadWrite(false);
		startLocField1.setEnabled(false);
		endLocField1.setEnabled(false);
		des.setEnabled(false);	
		
		ctemp.setEnabled(true);
		cMobil.setEnabled(true);
		endDateTimeField.setValue(new Timestamp(System.currentTimeMillis()));
		endDateTimeField.setReadWrite(true);
		endLocField.setVisible(true);
		endOdometerValueField.setReadWrite(true);
		endFuelInTankField.setReadWrite(false);
		dmgQtyField.setReadWrite(true);
		vehicleInspectionField.setEnabled(true);
		fuelPurchasedField.setReadWrite(true);
		enddes.setEnabled(true);	
		fualReqField.setValue("0.00");
		fualallocField.setValue("0.00");
		fualallocField.setReadWrite(true);
		
		if(isThirdParty.isSelected())
		{			
			tpEndRow.setVisible(true);
			rcvAmtField.setReadWrite(true);
			tpRow.setVisible(true);
		} else {
			
			rcvAmtField.setValue(null);
			tpEndRow.setVisible(false);
			tpRow.setVisible(false);
		}
	}
	
	private void startTripDisable(){
		
		cityType.setSelectedItem(null);
		cityType.setDisabled(true);
		
		isThirdParty.setSelected(false);
		isThirdParty.setEnabled(false);
		isCashParty.setSelected(false);
		isCashParty.setEnabled(false);
		customerSearch.setReadWrite(false);
		customerBox.setEnabled(false);
		driverSearch.setReadWrite(false);
		helperSearch.setReadWrite(false);
		driverNameField.setEnabled(false);
		helperNameField.setEnabled(false);
		dateTimeField.setReadWrite(false);
		tripField.setReadWrite(false);
		odometerValueField.setReadWrite(false);
		fuelInTankField.setReadWrite(false);
		startLocField1.setEnabled(false);
		endLocField1.setEnabled(false);
		acoilValueField.setReadWrite(false);
		fuelPumpSearch.setReadWrite(false);
		productSearch.setReadWrite(false);
		prodQtyField.setReadWrite(false);
		gatePassField.setEnabled(false);
		lcField.setReadWrite(false);
		des.setEnabled(false);
		
	}
	
	private void endTripDisable(){
		
		endDateTimeField.setReadWrite(false);
		endLocField.setVisible(false);
		ctemp.setEnabled(false);
		cMobil.setEnabled(false);
		endOdometerValueField.setReadWrite(false);
		distCoveredField.setReadWrite(false);
		fualallocField.setReadWrite(false);
		fuelPurchasedField.setReadWrite(false);
		endFuelInTankField.setReadWrite(false);		
		dmgQtyField.setReadWrite(false);
		vehicleInspectionField.setEnabled(false);
		dmgEstimateField.setEnabled(false);
		inspectedBySearch.setReadWrite(false);
		rcvAmtField.setReadWrite(false);
		enddes.setEnabled(false);
		
	}	
	
	private void clearText() {
		
		vehicle_info_id = 0;
		vehicle_tripID = 0;
		vehicleSearch.setValue(null);
		
		city = "";
		cityType.setSelectedItem(null);
		isThirdParty.setSelected(false);
		tpRow.setVisible(false);
		customerBox.setValue(null);
		customerID = 0;
		customerLocationID = 0;
		customerSearch.setValue(null);
		isCashParty.setSelected(false);
		
		///////////////////start//////////////////
		driverID=0;		
		driverSearch.setValue(null);
		driverNameField.setValue(null);
		
		helperID=0;		
		helperSearch.setValue(null);
		helperNameField.setValue(null);
		
		dateTimeField.setValue(new Timestamp(System.currentTimeMillis()));
	
		tripField.setValue(null);
		odometerValueField.setValue(Env.ZERO);
		fuelInTankField.setValue(null);
		acoilValueField.setValue(Env.ZERO);
		fuelPumpID = 0;
		fuelPumpSearch.setValue(null);
		startLocField1.setValue(null);
		endLocField1.setValue(null);
		M_Product_ID = 0;
		productSearch.setValue(null);
		prodQtyField.setValue(Env.ZERO);
		gatePassField.setValue(null);
		lcID = 0;
		lcField.setValue(null);
		des.setValue(null);
				
		////////////////////End///////////////////
		
		endDateTimeField.setValue(new Timestamp(System.currentTimeMillis()));
		endDateTimeField.setReadWrite(false);
		endLocField.setVisible(false);
		ctemp.setChecked(false);		
		cMobil.setChecked(false);
		endOdometerValueField.setValue(Env.ZERO);
		distCoveredField.setValue(null);
		fualReqField.setValue(null);
		fualallocField.setValue(Env.ZERO);
		fuelPurchasedField.setValue(Env.ZERO);
		endFuelInTankField.setValue(null);	
		dmgQtyField.setValue(Env.ZERO);		
		vehicleInspectionField.setValue(null);
		dmgEstimateField.setValue(null);
		inspectedBy_ID = 0;
		inspectedBySearch.setValue(null);
		rcvAmtField.setValue(Env.ZERO);
		enddes.setValue(null);
		
	}

	
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)endDateTimeField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction, AD_Org_ID))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	private void isCheck() throws Exception{
		
		ListItem listitemTimeField = timeField.getSelectedItem();
		Object timeFieldvalue =null;
		KeyNamePair timeFieldKeyNamePair = null;
		if ( listitemTimeField != null)
		{
			timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
			timeFieldvalue= timeFieldKeyNamePair.getKey();
			time_ID=Integer.valueOf( timeFieldvalue+"").intValue();
		}	
		if(time_ID == -1)
		{
			Dialog.error(m_WindowNo, "FillMandatory", "Please select one Time from the list.");
			return;
		}
		
		if(time_ID==1)
		{

			if(vehicleSearch.getValue()==null)
			{
				Dialog.error(m_WindowNo, "FillMandatory", "provide a vehicle id.");
				return;
			}
			
			if(cityType.getSelectedItem() == null) {
				Dialog.error(m_WindowNo, "FillMandatory", "Please select In-City / Out-City");
				return;
			} else {
				Radio type = (Radio) cityType.getSelectedItem();
				city = type.getLabel();
			}
		
			if(isThirdParty.isSelected()) {
				
				if(driverNameField.getValue() == null) {
					Dialog.error(m_WindowNo, "FillMandatory","Enter Driver Name");
					return;
				}
				String helername = helperNameField.getValue();
				if(helername == null) {
					Dialog.error(m_WindowNo, "FillMandatory","Enter Helper Name");
					return;
				}
			} else {
				
				if(driverID <= 0)
				{
					Dialog.error(m_WindowNo, "FillMandatory","Enter Driver");
					return;
				}
				if(helperID <= 0)
				{
					Dialog.error(m_WindowNo, "FillMandatory","Enter Helper");
					return;
				}
			}

			Timestamp DateTrx = (Timestamp)dateTimeField.getValue();
			if (DateTrx == null)
			{
				Dialog.error(m_WindowNo, "FillMandatory", "select date and time.");
				return;
			}
			
			if(tripField.getValue()==null)
			{
				Dialog.error(m_WindowNo, "FillMandatory","provide trip");
				return;
			}
			if(tripField.getValue()!= null)
			{
				BigDecimal trip=(BigDecimal)tripField.getValue();
				if(trip.signum()<= 0)
				{
					Dialog.error(m_WindowNo, "you can not give negative or zero value for Trip field");
					return;
				}
			}
			
			if(odometerValueField.getValue() == null) {
				Dialog.error(m_WindowNo, "FillMandatory","Start Odometer Value");
				return;
			}
			if(((BigDecimal)odometerValueField.getValue()).compareTo(Env.ZERO) < 0)
			{
				BigDecimal od=(BigDecimal)odometerValueField.getValue();
				if(od.signum()< 0)
				{
					Dialog.error(m_WindowNo, "you can not give negative value for odometer value field");
					return;
				}
			}

			if(fuelInTankField.getValue()==null)
			{
				Dialog.error(m_WindowNo, "FillMandatory","provide start Capacity");
				return;
			}
			if(fuelInTankField.getValue() != null)
			{
				BigDecimal fuel=(BigDecimal)fuelInTankField.getValue();
				if(fuel.signum()< 0)
				{
					Dialog.error(m_WindowNo, "you can not give negative value for Capacity field");
					return;
				}
			}
			
			/*
			ListItem startLocSelection=startLocField1.getSelectedItem();
			Object startLocFieldvalue =null;
			KeyNamePair startLocFieldKeyNamePair = null;
			int startLoc_id=0;
			if (startLocSelection != null)
			{
				startLocFieldKeyNamePair  = (KeyNamePair)startLocSelection.getValue();
				startLocFieldvalue = startLocFieldKeyNamePair.getKey();
				startLoc_id = Integer.valueOf( startLocFieldvalue+"").intValue();
		
				if(startLoc_id <= 0)
				{
					Dialog.error(m_WindowNo, "FillMandatory","provide start location");
					return;
				}
			}
			
			ListItem endLocSelection=endLocField1.getSelectedItem();
			Object endLocFieldvalue =null;
			KeyNamePair endLocFieldKeyNamePair = null;
			int endLoc_id=0;
			if (endLocSelection != null)
			{
				endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
				endLocFieldvalue= endLocFieldKeyNamePair.getKey();
				endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
		
				if(endLoc_id <= 0)
				{
					Dialog.error(m_WindowNo, "FillMandatory","Select an end location");
					return;
				}
			}
			*/
			
			if(startLocField1.getValue() == null) {
				Dialog.error(m_WindowNo, "FillMandatory","provide start location");
				return;
			} else {
				String startLoc = "";
				startLoc = (String) startLocField1.getValue();
				if(startLoc.trim().length() < 2) {
					Dialog.error(m_WindowNo, "FillMandatory","provide valid start location");
					return;
				}
			}
			if(endLocField1.getValue() == null) {
				Dialog.error(m_WindowNo, "FillMandatory","provide end location");
				return;
			} else {
				String endLoc = "";
				endLoc = (String) endLocField1.getValue();
				if(endLoc.trim().length() < 2) {
					Dialog.error(m_WindowNo, "FillMandatory","provide valid end location");
					return;
				}
			}		
		}
		if(time_ID==2)
		{
			if(vehicleSearch.getValue()==null)
			{
				Dialog.error(m_WindowNo, "FillMandatory", "provide a vehicle id.");
				return;
			}
			BigDecimal startOdmtrValue=Env.ZERO;
			startOdmtrValue=getStartOdometerValue(vehicle_info_id);
			Timestamp enterEndDate = (Timestamp)endDateTimeField.getValue();
			if (enterEndDate == null)
			{
				Dialog.error(m_WindowNo, "FillMandatory", "select End date and time.");
				return;
			}
			if(enterEndDate.getTime()<startDate.getTime()){
				Dialog.error(m_WindowNo, "FillMandatory", "End date and time should be grater than trip start data and time.");
				return;
			}
			
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="User No Access In This Date. Date <br>"+isPeriodOpen;
				Dialog.error(m_WindowNo, "Error", isPeriodOpen);
				return ;
			}
			
			/*
			ListItem endLocSelection=endLocField.getSelectedItem();
			Object endLocFieldvalue =null;
			KeyNamePair endLocFieldKeyNamePair = null;
			int endLoc_id=0;
			if (endLocSelection != null)
			{
				endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
				endLocFieldvalue= endLocFieldKeyNamePair.getKey();
				endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
		
				if(endLoc_id <= 0)
				{
					Dialog.error(m_WindowNo, "FillMandatory","Select an end location");
					return;
				}
			}
			*/
			
			if(endLocField.getValue() == null) {
				Dialog.error(m_WindowNo, "FillMandatory","provide end location");
				return;
			} else {
				String endLoc = "";
				endLoc = (String) endLocField.getValue();
				if(endLoc.trim().length() < 2) {
					Dialog.error(m_WindowNo, "FillMandatory","provide valid end location");
					return;
				}
			}
			
			if(startOdmtrValue.compareTo(Env.ZERO) > 0)
			{
				if(endOdometerValueField.getValue().equals(Env.ZERO))
				{
					Dialog.error(m_WindowNo, "FillMandatory","provide end odometer value");
					return;
				}
				if(((BigDecimal)endOdometerValueField.getValue()).compareTo(Env.ZERO) <= 0)
				{
					BigDecimal ed=(BigDecimal)endOdometerValueField.getValue();
					if(ed.signum()<= 0)
					{
						Dialog.error(m_WindowNo, "you can not give zero or negative  value for end odometer value field");
						return;
					}
				}
				if(distCoveredField.getValue()==null)
				{
					Dialog.error(m_WindowNo, "Error","distance covered field error");
					return;
				}
				if(distCoveredField.getValue() != null)
				{
					BigDecimal fuel=(BigDecimal)distCoveredField.getValue();
					if(fuel.signum()<= 0)
					{
						BigDecimal ed=(BigDecimal)endOdometerValueField.getValue();
						Dialog.error(m_WindowNo, "Distance covered Should be garter than Zero" +
								"<br> Start Odometer Value= " +ed.add(fuel.abs())+
								"<br> So, End Odometer Value Should be Grated then "+ed.add(fuel.abs()));
						return;
					}
				}
			}
			else
			{
				if(distCoveredField.getValue()==null)
				{
					Dialog.error(m_WindowNo, "FillMandatory","provide value for distance covered field");
					return;
				}
				if(distCoveredField.getValue() != null)
				{
					BigDecimal fuel=(BigDecimal)distCoveredField.getValue();
					if(fuel.signum()<= 0)
					{
						Dialog.error(m_WindowNo, "you can not give zero or negative  value for distance covered field");
						return;
					}
				}
			}							
			
			if(fuelPurchasedField.getValue()==null)
			{
				Dialog.error(m_WindowNo, "FillMandatory","provide fuel purchased amount");
				return;
			}
			
			if(fuelPurchasedField.getValue() != null)
			{
				BigDecimal fuelp=(BigDecimal)fuelPurchasedField.getValue();
				if(fuelp.signum()< 0)
				{
					Dialog.error(m_WindowNo, "you can not give negative or zero  value for fuel purchased field");
					return;
				}
			}
			
			BigDecimal fualReq=(BigDecimal)fualReqField.getValue();
			if(fualReq.signum()< 1)
			{
				Dialog.error(m_WindowNo, "Fuel Required not Found For this Vehicle " +
						"<br> KPLStandard not Found For this Vehicle");
				return;
			}
			//============ Added by Shusmita on 06-05-2015===========
			BigDecimal startFuelInTankValue=Env.ZERO;
			startFuelInTankValue=getStartFuelInTankValue(vehicle_info_id);
			BigDecimal fuelp=(BigDecimal)fuelPurchasedField.getValue();
			BigDecimal endfuel=(BigDecimal)endFuelInTankField.getValue();

			if(startFuelInTankValue.compareTo(Env.ZERO) == 0){
				if(fuelp.compareTo(Env.ZERO) == 0){
					Dialog.error(m_WindowNo, "you can not give zero  value for fuel purchased field as the start Capacity is zero.");
					return;
				}	
				else{
					if(fuelp.compareTo(endfuel) < 0)
					{
						Dialog.error(m_WindowNo, "Value for Fuel Purchased field must be greater than value of End Capacity field. ");
						return;
					}	
				}
			}
			BigDecimal fualalloc=(BigDecimal)fualallocField.getValue();
			if(fualallocField.getValue()==null)
			{
				Dialog.error(m_WindowNo, "FillMandatory","provide Fuel Allocated amount");
				return;
			}
			if(fualalloc.compareTo(Env.ZERO) != 1){
				Dialog.error(m_WindowNo, "you can not give zero/Negetive value for Fuel Allocated field. ");
				return;
			}
			if(fualalloc.compareTo(startFuelInTankValue) > 0)
			{
				BigDecimal minPurchaseValue=fualalloc.subtract(startFuelInTankValue);
				
				if(minPurchaseValue.compareTo(Env.ZERO) > 0 && fuelp.compareTo(minPurchaseValue) < 0)
				{
					Dialog.error(m_WindowNo, "Value for Fuel Purchased field must be equal/greater than "+minPurchaseValue+" .");
					return;
				}	
			}
			//============ End
			
			if(((BigDecimal)dmgQtyField.getValue()).compareTo(Env.ZERO) < 0)
			{
				Dialog.error(m_WindowNo, "FillMandatory","you can not give negative  value for damage quantity field");
				return;
			}

			ListItem vehicleInspectionSelection=vehicleInspectionField.getSelectedItem();
			Object vehicleInspectionFieldvalue =null;
			KeyNamePair vehicleInspectionFieldKeyNamePair = null;
			int vehicleInspection_id=0;
			if (vehicleInspectionSelection != null){
				vehicleInspectionFieldKeyNamePair  = (KeyNamePair)vehicleInspectionSelection.getValue();
				vehicleInspectionFieldvalue= vehicleInspectionFieldKeyNamePair.getKey();
				vehicleInspection_id=Integer.valueOf( vehicleInspectionFieldvalue+"").intValue();
				if(vehicleInspection_id <= 0)
				{
					Dialog.error(m_WindowNo, "FillMandatory","Select vehicle inspection");
					return;
				}
				if((vehicleInspection_id == 2) ||(vehicleInspection_id == 3))
				{
					dmgEstimateField.setEnabled(true);
					String dmgvl="";
					dmgvl=(String)dmgEstimateField.getValue();
					if(dmgvl=="")
					{
						Dialog.error(m_WindowNo, "FillMandatory","provide damage value");
						return;
					}
					try {
						//BigDecimal aa= new BigDecimal(""+dmgvl);
					} catch (Exception e) {
						Dialog.error(m_WindowNo, "FillMandatory","Damage value should be Number");
						return;
					}
				}
				
			}
			if(vehicleInspection_id <= 0)
			{
				Dialog.error(m_WindowNo, "FillMandatory","Select vehicle inspection");
				return;
			}
			
			endFuelInTankField.setValue(fuelp.add(startFuelInTankValue).subtract(fualalloc));
			if(endFuelInTankField.getValue()==null)
			{
				Dialog.error(m_WindowNo, "FillMandatory","provide end Capacity");
				return;
			}
			
			if(endFuelInTankField.getValue() != null)
			{
				BigDecimal fuel=(BigDecimal)endFuelInTankField.getValue();
				if(fuel.signum()< 0)
				{
					Dialog.error(m_WindowNo, "you can not give negative  value for Capacity field");
					return;
				}
			}
			if(isThirdParty.isChecked()) {
				
				BigDecimal rcvAmt = Env.ZERO;
				if (rcvAmtField.getValue() == null) {
					Dialog.error(m_WindowNo, "Please Enter Receive Amount");
					return;
				} else {
					rcvAmt = rcvAmtField.getValue();

					if(rcvAmt.compareTo(Env.ZERO)<=0) {
						Dialog.error(m_WindowNo, "Please Enter a Valid Receive Amount");
						return;
					}
				}
				
				c_doctype_id = getDocType_ID("AR Invoice");
				if(c_doctype_id <= 0) {
					Dialog.error(m_WindowNo, "Document Type AR Invoice Not Found");
					return;
				}
				
				charge_ID = getCharge_ID();
				if(charge_ID <= 0) {
					Dialog.error(m_WindowNo, "No Fleet Income Charge Found");
					return;
				}
				
				if(isCashParty.isChecked()) {
					customerID = getBP_ID("Sundry Customer (Fleet)");
					if(customerID <= 0) {
						Dialog.error(m_WindowNo, "Customer not Found. Name: Sundry Customer (Fleet)");
						return;
					}
					
					if(customerBox.getValue() == null) {
						Dialog.error(m_WindowNo, "FillMandatory","provide customer name");
						return;
					} else {
						String customer = "";
						customer = (String) customerBox.getValue();
						if(customer.trim().length() < 2) {
							Dialog.error(m_WindowNo, "FillMandatory","provide valid customer name");
							return;
						}
					}
				} 
				if(customerID <= 0) {
					Dialog.error(m_WindowNo, "Please Enter Customer");
					return;
				}
				String sql = "select c_bpartner_location_id from c_bpartner_location cb "
						+ "where c_bpartner_id = "+customerID+" limit 1";
				customerLocationID = DB.getSQLValue(get_TrxName(), sql);
				if (customerLocationID <= 0) {
					Dialog.error(m_WindowNo, "No Location found for the customer");
					return;
				}
			}
		}
		
		try {
			Dialog.ask(m_WindowNo, "", "Do You Want To Save ?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
					if(result)
					{
						try 
						{
							cmd_save();
						} 
						catch (Exception e) {
							e.printStackTrace();
						}
					}
					else{
						return;
					}
				}
			});
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private void cmd_save(){
		
		X_Vehicle_Trip vTrip =null;
		boolean isCommit=true;
		String info="";
		
		ListItem listitemTimeField = timeField.getSelectedItem();
		Object timeFieldvalue =null;
		KeyNamePair timeFieldKeyNamePair = null;
		if ( listitemTimeField != null)
		{
			timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
			timeFieldvalue= timeFieldKeyNamePair.getKey();
			time_ID=Integer.valueOf( timeFieldvalue+"").intValue();
		}	
		if(time_ID == -1)
		{
			Dialog.error(m_WindowNo, "FillMandatory", "Please select one Time from the list.");
			return;
		}
		
		//int startLoc_id=0;
		//int endLoc_id=0;
		if(time_ID==1)
		{
/*
			ListItem startLocSelection = startLocField1.getSelectedItem();
			Object startLocFieldvalue =null;
			KeyNamePair startLocFieldKeyNamePair = null;
			
			if (startLocSelection != null)
			{
				startLocFieldKeyNamePair = (KeyNamePair)startLocSelection.getValue();
				startLocFieldvalue = startLocFieldKeyNamePair.getKey();
				startLoc_id = Integer.valueOf( startLocFieldvalue+"").intValue();
		
				if(startLoc_id <= 0)
				{
					Dialog.error(m_WindowNo, "FillMandatory","Select start location");
					return;
				}
			}
			ListItem endLocSelection=endLocField1.getSelectedItem();
			Object endLocFieldvalue =null;
			KeyNamePair endLocFieldKeyNamePair = null;
			
			if (endLocSelection != null){
				endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
				endLocFieldvalue= endLocFieldKeyNamePair.getKey();
				endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
		
				if(endLoc_id <= 0){
					Dialog.error(m_WindowNo, "FillMandatory","Select end location");
					return;
				}
			}
			*/
			
			if(startLocField1.getValue() == null) {
				Dialog.error(m_WindowNo, "FillMandatory","provide start location");
				return;
			} else {
				String startLoc = "";
				startLoc = (String) startLocField1.getValue();
				if(startLoc.trim().length() < 2) {
					Dialog.error(m_WindowNo, "FillMandatory","provide valid start location");
					return;
				}
			}
			if(endLocField1.getValue() == null) {
				Dialog.error(m_WindowNo, "FillMandatory","provide end location");
				return;
			} else {
				String endLoc = "";
				endLoc = (String) endLocField1.getValue();
				if(endLoc.trim().length() < 2) {
					Dialog.error(m_WindowNo, "FillMandatory","provide valid end location");
					return;
				}
			}
		}
		try
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				Dialog.error(m_WindowNo, info+"<br>"+"Data Not Save");
				isCommit=false;
				return;
			}
	      	
	    	if(trx.isActive() && isCommit)
			{
	      		vTrip = new X_Vehicle_Trip(Env.getCtx(),0,get_TrxName());
			 	if(time_ID==1)
			 	{
					BigDecimal ACFuel=(BigDecimal)acoilValueField.getValue();
					Timestamp DateDoc = (Timestamp)dateTimeField.getValue();
					BigDecimal trip=(BigDecimal)tripField.getValue();
					BigDecimal sfintnk=Env.ZERO;
					sfintnk=(BigDecimal)fuelInTankField.getValue();
					BigDecimal sodmtr=Env.ZERO;
					sodmtr=(BigDecimal)odometerValueField.getValue();
						
					String startDesc="";
					startDesc =(String)des.getValue();
					String gatePassNo = "";
					gatePassNo = (String)gatePassField.getValue();
					sTrip = getProcessForStartTrip(vehicle_info_id,get_TrxName());
					if(!sTrip)
					{
						vTrip.setAD_Org_ID(AD_Org_ID);
						vTrip.setC_BPartner_ID(driverID);
						vTrip.setC_BPartnerHelper_ID(helperID);
						vTrip.setVehicle_Info_ID(vehicle_info_id);
						vTrip.setDate1(DateDoc);
						vTrip.settrip(trip);
						vTrip.setprocess(false);
						vTrip.setsodmtr(sodmtr);
						vTrip.setsfintnk(sfintnk);
						//vTrip.setFrom_location_ID(startLoc_id);
						//vTrip.setTo_Location_ID(endLoc_id);
						vTrip.setsdesc(startDesc);
						vTrip.setACFuel(ACFuel);
						vTrip.setDocStatus("DR");
						vTrip.setM_Product_ID(M_Product_ID);
						vTrip.setQty((BigDecimal)prodQtyField.getValue());
						vTrip.setGatePassNo(gatePassNo);
						vTrip.setT_LetterOfCredit_ID(lcID);
						vTrip.setC_BP_FuelPumpParty_ID(fuelPumpID);
						vTrip.set_ValueOfColumn("StartLocation", startLocField1.getValue());
						vTrip.set_ValueOfColumn("EndLocation", endLocField1.getValue());
						vTrip.set_ValueOfColumn("CityInOut", city);
						
						if(isThirdParty.isChecked()) {
							vTrip.setisThirdParty(isThirdParty.isChecked());
							vTrip.setC_BPartnerCustomer_ID(customerID);
							if(isCashParty.isChecked()) {
								String customerName = "";
								customerName = (String) customerBox.getValue();
								vTrip.setCustomerName(customerName);
								vTrip.setisCashParty(isCashParty.isChecked());
							}
						}
						
						
						if(!vTrip.save())
						{
							isCommit=false;
							info="Could not save in the custom table.";
						}
						else
						{
							 info =info+"Trip Start Save successfully.<br> Trip Document NO: "+ vTrip.getValue();
						}
					}
					else
					{
						isCommit=false;
						info =info+"Already there is one start trip entry for this vehicle.One end trip entry has to be given first.";
						startTripDisable();
					}
			 	}
				
				if(time_ID==2)
				{
					BigDecimal eodmtr = Env.ZERO;
					Timestamp enterEndDate = (Timestamp)endDateTimeField.getValue();
					eodmtr = (BigDecimal)endOdometerValueField.getValue();
					BigDecimal efuintnk = Env.ZERO;
					efuintnk = (BigDecimal)endFuelInTankField.getValue();
					BigDecimal dmgQty=Env.ZERO;
					dmgQty=(BigDecimal)dmgQtyField.getValue();
					BigDecimal fuelPurchased=Env.ZERO;
					fuelPurchased=(BigDecimal)fuelPurchasedField.getValue();
					String dmgval="";
					dmgval=(String)dmgEstimateField.getValue();
					ListItem vehicleInspectionSelection=vehicleInspectionField.getSelectedItem();
					KeyNamePair vehicleInspectionFieldKeyNamePair = null;
					if (vehicleInspectionSelection != null)
					{
						vehicleInspectionFieldKeyNamePair  = (KeyNamePair)vehicleInspectionSelection.getValue();						
				
					}
					String vehicleIns=(String)vehicleInspectionFieldKeyNamePair.getName();
					
					BigDecimal distCovered=Env.ZERO;
					BigDecimal startOdmtrValue=Env.ZERO;
					startOdmtrValue=getStartOdometerValue(vehicle_info_id);
					
					if(startOdmtrValue.compareTo(Env.ZERO) > 0)
					{
						distCovered=eodmtr.subtract(startOdmtrValue);
						distCoveredField.setValue(distCovered);
					}
					else
					{
						distCovered=(BigDecimal)distCoveredField.getValue();
					}		
					
					/*
					ListItem endLocSelection=endLocField.getSelectedItem();
					Object endLocFieldvalue =null;
					KeyNamePair endLocFieldKeyNamePair = null;
					endLoc_id=0;
					if (endLocSelection != null)
					{
						endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
						endLocFieldvalue= endLocFieldKeyNamePair.getKey();
						endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
				
						if(endLoc_id <= 0)
						{
							Dialog.error(m_WindowNo, "FillMandatory","Select an end location");
							return;
						}
					}
					*/
					String endLoc = "";
					if(endLocField.getValue() == null) {
						Dialog.error(m_WindowNo, "FillMandatory","provide end location");
						return;
					} else {						
						endLoc = (String) endLocField.getValue();
						if(endLoc.trim().length() < 2) {
							Dialog.error(m_WindowNo, "FillMandatory","provide valid end location");
							return;
						}
					}
					
					String endDesc="";
					endDesc=(String)enddes.getValue();
					BigDecimal FuelRequired = (BigDecimal)fualReqField.getValue();
					BigDecimal fualalloc = (BigDecimal)fualallocField.getValue();
					eTrip = getVehicleTripID(vehicle_info_id,get_TrxName());
					
					if(eTrip)
					{
						vTrip= new X_Vehicle_Trip(Env.getCtx(), vehicle_tripID, get_TrxName());
						
						vTrip.setdmgqty(dmgQty);
						vTrip.setdmgvalue(dmgval);
						vTrip.setefintnk(efuintnk);
						vTrip.seteodmtr(eodmtr);
						vTrip.setfprchsd(fuelPurchased);
						vTrip.setprocess(true);
						vTrip.settmpok(ctemp.isChecked());
						vTrip.setedesc(endDesc);
						vTrip.setvehinsp(vehicleIns);
						vTrip.setDistanceCovered(distCovered);
						vTrip.setDateFinish(enterEndDate);
						vTrip.setMobilOK(cMobil.isChecked());
						vTrip.setFuel_Allocated(fualalloc);
						vTrip.setFuel_Required(FuelRequired);
						vTrip.set_ValueOfColumn("EndLocation", endLoc);
						vTrip.set_ValueOfColumn("InspectedBy_ID", inspectedBy_ID);
						
						if(!vTrip.save())
						{
							isCommit=false;
							info="Record can not be saved.<br> Document NO: "+ vTrip.getValue();
						}
						else
						{
							 info =info+"Trip End Save successfully.<br> Trip Document NO: "+ vTrip.getValue();
						}
					}else{
						isCommit=false;
						info="There is no start trip entry for this vehicle..<br> Document NO: "+ vTrip.getValue();
						vehicle_tripID=0;
					}
					
					if(isThirdParty.isChecked()) {
						
						BigDecimal rcvAmt = rcvAmtField.getValue();
						
						MInvoice inv =  new MInvoice(Env.getCtx(), 0, get_TrxName());
						inv.setAD_Org_ID(AD_Org_ID);
						inv.setIsSOTrx(true);
						inv.setC_BPartner_ID(customerID);
						inv.setDocStatus(MInvoice.DOCSTATUS_Drafted);
						inv.setDocAction(MInvoice.DOCACTION_Complete);
						inv.setDateAcct(enterEndDate);
						inv.setDateInvoiced(enterEndDate);
						inv.setC_DocType_ID(c_doctype_id);
						inv.setC_DocTypeTarget_ID(c_doctype_id);						
						inv.setC_Currency_ID(322);
						inv.setPaymentRule("P");
						inv.setC_PaymentTerm_ID(1000000);
						inv.setM_PriceList_ID(1000000);
						inv.setC_BPartner_Location_ID(customerLocationID);
						if(isCashParty.isChecked()) {
							String customerName = (String) customerBox.getValue();
							inv.set_ValueOfColumn("CustomerName", customerName);
						}
						
						boolean isSaveInv = inv.save();
						if (!isSaveInv) {
							isCommit = false;
							info = info + "Sales Invoice not saved";
						} else {
							info = info + "\nInvoice Created Successfully. Invoice Doc: "+inv.getDocumentNo();
						}
						
						
						if (charge_ID > 0 && isCommit) {
							MInvoiceLine mInvoiceLine = new MInvoiceLine(Env.getCtx(), 0, get_TrxName());
							boolean isSave_InvLine = false;

							mInvoiceLine.setC_Invoice_ID(inv.get_ID());
							mInvoiceLine.setC_Charge_ID(charge_ID);
							mInvoiceLine.setQtyInvoiced(Env.ONE);
							mInvoiceLine.setQtyEntered(Env.ONE);
							mInvoiceLine.setPriceActual(rcvAmt);
							mInvoiceLine.setPriceEntered(rcvAmt);
							mInvoiceLine.setPriceList(rcvAmt);
							mInvoiceLine.setPriceLimit(rcvAmt);
							mInvoiceLine.set_ValueOfColumn("Vehicle_Trip_ID", vehicle_tripID);
							mInvoiceLine.setLine(10);
							isSave_InvLine = mInvoiceLine.save();

							if (!isSave_InvLine) {
								info = info + "Invoice Line Not Saved.";
								isCommit = false;
							}
						}
						
					}
				}
				if (isCommit == true)
				{
					trx.commit();					
					Dialog.info(m_WindowNo, "info", info);
					clearText();
					if(time_ID==1)
						startTripDisable();
					if(time_ID==2)
						endTripDisable();
				}
				else
				{
					try{
						trx.rollback();
						info = info+ " Transaction Rolled Back.";
						Dialog.error(m_WindowNo, "Message", info);
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}
			}
	    }
		catch(Exception e){
			try{
				trx.rollback();
				info = e+info+ " Transaction Rolled Back.";
				Dialog.error(m_WindowNo, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
		}finally{
			if(trx !=null){
				trx.close();
			}
			trx = null; 
		}
	}
	
	private boolean getVehicleTripID(int vehicleInfo_ID,String trxName){
		Boolean ok=false;
		startDate=null;
		vehicle_tripID=0;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		String sql = ""
			+"SELECT Vehicle_Trip_ID,date1 FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND process='N'";
		
		log.fine("InvSQL=" + sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(),get_TrxName()); //=========== null
			rs = pstmt.executeQuery();
			while (rs.next()){
				vehicle_tripID=rs.getInt(1);
				startDate =rs.getTimestamp(2);
				
				if(vehicle_tripID > 0){
					ok=true;
				}
			}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return ok;
	}
	
	private boolean getProcessForStartTrip(int vehicleInfo_ID, String trxName){
		Boolean ok=false;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+"SELECT Vehicle_Trip_ID FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND (process='N' or process='')";
		
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName()); //============null
				rs = pstmt.executeQuery();
				while (rs.next()){
					vehicle_tripID=rs.getInt(1);
				}
				if(vehicle_tripID > 0){
					ok=true;
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return ok;
	}
	
	private BigDecimal getvehicleCapacity(int vehicleInfo_ID){
		BigDecimal cap=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		String sql = ""
			+"select tankcapacity from vehicle_Info where vehicle_Info_ID="+vehicleInfo_ID;
		System.out.println("getVehicleTripID :::::  "+sql);
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					cap=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return cap;
	}
	
	private BigDecimal getodometerValue(int vehicleInfo_ID){
		BigDecimal sodmtr=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		String sql = " select eodmtr from vehicle_trip where vehicle_info_ID="+vehicleInfo_ID
				+ "  and DocStatus='CO' order by vehicle_trip_ID desc ";
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				if (rs.next()){
					sodmtr=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sodmtr;
	}
	
	private int getAD_Column_ID(String tableName, String columnName){
		int AD_Column_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+" Select c.ad_column_id from ad_table t" +
			" join ad_column c on(t.ad_table_id = c.ad_table_id)" +
			" where t.tablename = '"+tableName+"' and c.columnname = '"+columnName+"' ";
		log.fine("InvSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Column_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return AD_Column_ID;
	}
	
	private int getAD_Reference_ID(String tableName, String columnName){
		int AD_Reherence_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = "" +
			" Select r.ad_reference_id from ad_table t " +
			" join ad_column c on(t.ad_table_id = c.ad_table_id) " +
			" join ad_reference r on (c.ad_reference_value_id = r.ad_reference_id) " +
			" where t.tablename = '"+tableName+"' and c.columnname = '"+columnName+"' ";
		log.fine("InvSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Reherence_ID = rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return AD_Reherence_ID;
	}

	private BigDecimal getStartOdometerValue(int vehicleInfo_ID){
		BigDecimal sodmtr=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+"SELECT sodmtr,Vehicle_Trip_ID FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND (process='N' or process='')";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					sodmtr=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sodmtr;
	}
	
	private String getCityType(int vehicleInfo_ID) {
		
		String city = "";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+"SELECT CityType FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND (process='N' or process='')";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					city=rs.getString(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return city;
	}
	
	private int getendtripOrg(){
		
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		int to_location=0;
		String sql = ""
			+" select to_location_ID from vehicle_trip where  vehicle_trip_ID="+vehicle_tripID;
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					to_location=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return to_location;
	}
	
	private KeyNamePair[] getLocation(){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
			+" select ad_org_id,name from ad_org where ad_org_id != 0 and isActive='Y' and isSummary='N' AND AD_Client_ID=" +AD_Client_ID+
					" order by name ";	
			
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	private String getEndLocation(){
		
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String to_location="";
		String sql = ""
			+" select endlocation from vehicle_trip where  vehicle_trip_ID="+vehicle_tripID;
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					to_location=rs.getString(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return to_location;
	}
	
	private int getDocType_ID(String name) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int docType_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("SELECT C_DocType_ID " + " FROM C_DocType WHERE name = '" + name + "' " + " and ad_client_id= "
				+ AD_Client_ID + " and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				docType_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return docType_ID;
	}
	
	private int getCharge_ID() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int charge_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("SELECT C_Charge_ID " + " FROM C_Charge WHERE IsFleetCharge = 'Y' and ad_client_id= "
				+ AD_Client_ID + " and isActive='Y' limit 1");

		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				charge_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return charge_ID;
	}
	
	private int getBP_ID(String name) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int bp_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("SELECT C_BPartner_ID " + " FROM C_BPartner WHERE name = '" + name + "' " + " and ad_client_id= "
				+ AD_Client_ID + " and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				bp_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return bp_ID;
	}
	
	private BigDecimal getfuelbal( ){
		BigDecimal fuelbal=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		X_Vehicle_Trip vTrip= new X_Vehicle_Trip(Env.getCtx(),vehicle_tripID,null);

		String sql = " select round(coalesce(fuelsave,0)- (coalesce(fueladjust,0)-sum (coalesce(fa.adjustedfuelquantity,0))),3) as fuelbalance "+
				" from ( select sum(fuelsave) as fuelsave,sum(fueladjust) as fueladjust, c_bpartner_id "+
				" from(select ABS(coalesce(case when (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk)))<0 "+
				" then   (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk))) end,0)) as fueladjust "+
				" ,coalesce(case when (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk)))>=0 "+
				" then   (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk))) "+
				" end,0) as fuelsave ,v.c_bpartner_id from vehicle_trip v join vehicle_info vi on (vi.vehicle_info_id=v.vehicle_info_id) "+
				" left join vehicle_kpltransaction kpt on (kpt.vehicle_info_id=vi.vehicle_info_id and   trunc(v.date1) between kpt.startdate and kpt.enddate) "+
				" where (v.c_bpartner_id= "+vTrip.getC_BPartner_ID()
				+ " ) and v.docstatus = 'CO')a group by a.c_bpartner_id )b "+
				" left join t_fueladjustment  fa on (fa.c_bpartner_id=b.c_bpartner_id) group by fuelsave,fueladjust ";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					fuelbal=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return fuelbal;
	}
	
	private BigDecimal getKPLStandard(int vehicleInfo_ID){
		BigDecimal KPLStandard=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		X_Vehicle_Trip vTrip= new X_Vehicle_Trip(Env.getCtx(),vehicle_tripID,null);
		Date vDate=new Date (vTrip.getDate1().getTime()); 
		String sql = ""
			+" select KPLStandard from  vehicle_kpltransaction kpt "
			+" where kpt.vehicle_info_id="+vehicleInfo_ID
			+" and kpt.CityType = '"+city +"' and ' "+vDate
			+"' between kpt.startdate and kpt.enddate ";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					KPLStandard=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return KPLStandard;
	}
	
	//============== Added by Shusmita on 06-05-2015 ========================
	
	private BigDecimal getStartFuelInTankValue(int vehicleInfo_ID){
		BigDecimal sfintnk=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+"SELECT sfintnk FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND (process='N' or process='')";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					sfintnk=rs.getBigDecimal(1);			      
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sfintnk;
	}
	
	private void setThirdPartyInfo() {
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = "select isthirdparty, iscashparty, c_bpartnercustomer_id, customername, CityInOut "
				+ " from vehicle_trip where vehicle_trip_id = "+vehicle_tripID;
		
		log.fine("InvSQL=" + sql.toString());
		try{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()){
				isThirdParty.setSelected(rs.getBoolean(1));
				isCashParty.setSelected(rs.getBoolean(2));			
				customerID = rs.getInt(3);
				customerSearch.setValue(customerID);	
				customerBox.setValue(rs.getString(4));
				
				city = rs.getString(5);
				if(city.compareTo("In City") == 0) {
					cityType.setSelectedIndex(0);
				} else if(city.compareTo("Out City") == 0) {
					cityType.setSelectedIndex(1);
				}
				
				cityType.setDisabled(true);
				isCashParty.setEnabled(false);
				customerSearch.setReadWrite(false);
				customerBox.setEnabled(false);
			}
		rs.close();
		pstmt.close();
		pstmt = null;
		rs =null;
	}
	catch (SQLException e){
		log.log(Level.SEVERE, sql.toString(), e);
	}
	finally{
		try{
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
	}
	}

	private int getStatusID(){
		return statusID;
	}
	
	private void setStatusID(int status_id){
		statusID=status_id;
	}

	private String			m_trxName = null;
	private void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}
	private String get_TrxName()
	{
		return m_trxName;
	}
	

}
