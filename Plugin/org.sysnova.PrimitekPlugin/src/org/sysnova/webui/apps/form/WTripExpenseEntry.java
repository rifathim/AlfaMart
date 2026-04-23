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

/************************************************************************
 * 																		*
 * @work- This form is for generating Trip Expense Invoice              *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Raonak Islam Prova									        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      26-08-2025								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.Dialog;
import org.compiere.model.MActivity;
import org.compiere.model.MCharge;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MInvoiceLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;


public class WTripExpenseEntry extends CustomViewFormFactory implements IFormController,EventListener<Event>, ValueChangeListener 
{	
	private CustomForm form = new CustomForm();
	private int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WTripExpenseEntry.class);
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Panel parameterPanel = new Panel();

	private Groupbox grpSelectProd = new Groupbox();
	private Panel productListPanel = new Panel();
	private Grid productLayout = new Grid();
	private Rows productRows = productLayout.newRows();
	private Row productRow=null;
	private Row productColRow = null;
	
	private Groupbox grpTotal = new Groupbox();
	private Panel TotalPanel = new Panel();	
	private Grid TotalLayout = new Grid();
	private Rows TotalRows = TotalLayout.newRows();
	private Row TotalRow = null;
	
	///////////////////////////////////////////////////
	
	private Label orgLabel = new Label("Org");
	private Label orgFieldLabel = new Label("");
	
	private Label dateInvoicedLabel=new Label("Date");
	private WDateEditor dateInvoicedField =new WDateEditor("dateInvoiced", true, false, true,null);
	
	private Label BPartnerLabel = new Label("Business Partner");
	private WTableDirEditor BPartnerSearchField=null; 
	
	private Label locationLabel = new Label("Location");
	private Listbox locationField =  new Listbox();
	
	private Label activityLabel1=new Label("Segment");
	private Listbox activityField1 = new Listbox();	
	
	private Label functionLabel = new Label("Department");
	private Listbox functionField =  new Listbox();
	
	private Label vehicleLabel = new Label("Vehicle");
	private WTableDirEditor vehicleSearch = null;	
	
	private Label vehicleTripLabel = new Label("Vehicle Trip");
	private WTableDirEditor vehicleTripSearch = null;	
	
	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();
	
	private Button addBtn = new Button("ADD");
	
	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	////////////////////////////////////////////////////////	
	
	private int AD_Org_ID=0;
	private int AD_User_ID=0;
	private int C_BPartner_ID=0;
	private int location_ID=0;
	private int function_ID=0;
	private int segment_ID=0;
	private int vehicle_info_id=0;
	private int vehicle_trip_id=0;
	private int m_priceList_ID=0;
	private int c_doctype_id=0;
	
	private BigDecimal total = Env.ZERO;
	
	private ArrayList<Checkbox> m_selectionList = new ArrayList<>();
	private ArrayList<Integer> chargeList = new ArrayList<>();
	private ArrayList<WNumberEditor> amtFieldList = new ArrayList<>();
	
	private Trx trx = null;
	
	//////////////////////////////////////////////////////////////////////
	
	public WTripExpenseEntry()
	{	 
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{			
			dynParameter();
			if(AD_Org_ID <= 0) {
				Dialog.error(m_WindowNo, "Error", " Don't Login with * Organization .");
				return;
			}
			createSelectionPanel();
			createMainPanel();		
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}


	private void dynParameter() throws Exception {

		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		
		String validationcode=" C_BPartner.isActive='Y' and C_BPartner.isEmployee='Y' ";
		MLookup bpLookUp = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0,
				false, validationcode);
		BPartnerSearchField= new WTableDirEditor("C_BPartner_ID", true, false, true,bpLookUp);
		BPartnerSearchField.addValueChangeListener(this);
		
		//Vehicle
		int AD_Column_ID = getAD_Column_ID("Vehicle_Trip","Vehicle_Info_ID");
		int AD_Reference_ID = getAD_Reference_ID("Vehicle_Trip","Vehicle_Info_ID");
		String ValidationCodeVcl  = " Vehicle_Info.isActive = 'Y' ";
		MLookup lookupVcl = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "Vehicle_Info_ID", AD_Reference_ID, false, ValidationCodeVcl);
		vehicleSearch= new WTableDirEditor("Vehicle_Info_ID", true, false, true, lookupVcl);
		vehicleSearch.addValueChangeListener(this);
		
		//Vehicle Trip
		AD_Column_ID = getAD_Column_ID("Vehicle_Trip","Vehicle_Trip_ID");
		Env.setContext(Env.getCtx(), m_WindowNo, "vehicle", vehicle_info_id);
		String ValidationCodeVt = " Vehicle_Trip.isActive = 'Y' and Vehicle_Trip.Vehicle_Trip_ID in "
				+ "( SELECT Vehicle_Trip_ID FROM  Vehicle_Trip  "
				+ " WHERE  Vehicle_Info_ID = @vehicle@" 
				+ " AND process='Y' )";
		MLookup lookupVt = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "Vehicle_Trip_ID", 0, false, ValidationCodeVt);
		vehicleTripSearch= new WTableDirEditor("Vehicle_Trip_ID", true, false, true, lookupVt);
		vehicleTripSearch.addValueChangeListener(this);
		
		//  Date set to Current date
		dateInvoicedField.setValue(new Timestamp(System.currentTimeMillis()));
	}
	
	private void createSelectionPanel() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");		
		MOrg org = new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
		row1.appendCellChild(orgFieldLabel,2);
		
		dateInvoicedLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateInvoicedLabel,1);
		row1.appendCellChild(dateInvoicedField.getComponent(),2);
		
		row1.appendCellChild(BPartnerLabel,1);
		BPartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(BPartnerSearchField.getComponent(),2);
		ZKUpdateUtil.setWidth(BPartnerSearchField.getComponent() ,"100%");
		
		row1.appendCellChild(locationLabel,1);
		locationLabel.setStyle("font-weight:bold");
		locationField.setRows(1);
		locationField.setMold("select");
		KeyNamePair[] locationKeyNamePair = getLocation();
		locationField.setRows(1);
		locationField.setMold("select");
		ZKUpdateUtil.setWidth(locationField, "100%");
		for (int i = 0; i < locationKeyNamePair.length; i++)
		{
			locationField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
		}
		locationField.addActionListener(this);
		row1.appendCellChild(locationField,2);
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px; background:#F0F8FF");
		
		row1.appendCellChild(activityLabel1,1);
		activityLabel1.setStyle("font-weight:bold"); 
		activityField1.setRows(1);
		activityField1.setMold("select");
		activityField1.setName("type");
		KeyNamePair[] aListKeyNamePair = getActivity();
		ZKUpdateUtil.setWidth(activityField1, "100%");
		for (int i = 0; i < aListKeyNamePair.length; i++) {
			 
			activityField1.appendItem(aListKeyNamePair[i].getName(), aListKeyNamePair[i]); 
		} 
		activityField1.setEnabled(true);
		activityField1.addActionListener(this); 
		row1.appendCellChild(activityField1,2);
		
		row1.appendCellChild(functionLabel,1);
		functionLabel.setStyle("font-weight:bold");
		functionField.setRows(1);
		functionField.setMold("select");
		functionField.setName("type");
		KeyNamePair[] functionKeyNamePair = getfunction();
		functionField.setRows(1);
		functionField.setMold("select");
		functionField.setWidth("98%");
		for (int i = 0; i < functionKeyNamePair.length; i++)
		{
			functionField.appendItem(functionKeyNamePair[i].getName(), functionKeyNamePair[i]);
		}
		functionField.setEnabled(true);
		functionField.addActionListener(this);
		row1.appendCellChild(functionField,2);
						
		row1.appendCellChild(vehicleLabel,1);
		row1.appendCellChild(vehicleSearch.getComponent(),2);
		ZKUpdateUtil.setHflex(vehicleSearch.getComponent(), "true");
		vehicleLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(vehicleTripLabel,1);
		row1.appendCellChild(vehicleTripSearch.getComponent(),2);
		ZKUpdateUtil.setHflex(vehicleTripSearch.getComponent(), "true");
		vehicleTripLabel.setStyle("font-weight:bold");
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		descLabel.setStyle("font-weight:bold");
		row1.appendCellChild(descLabel,1);
		descField.setMultiline(true);
		row1.appendCellChild(descField,10);
		descField.setStyle("width:100%;height:100%");
		
		addBtn.addActionListener(this);
		addBtn.setStyle("color: green; font-weight:bold; font-size:14px; width:100%");
		row1.appendCellChild(addBtn, 1);
	}

	private void createMainPanel() {
		
		form.appendChild(grpSelectionPanel);

		Caption caption = new Caption("List");
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(false);
		grpSelectProd.setStyle("height:60%; overflow:auto; position:absolute; width:99%;");
		form.appendChild(grpSelectProd);
		
		grpTotal.setStyle("height:8%; overflow:auto; position:absolute; width:99%; top:82%;");
		grpTotal.setVisible(false);
		form.appendChild(grpTotal);

		confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
		confirmPanel.addActionListener(Events.ON_CLICK, this);
		form.appendChild(confirmPanel);
	
	}


	@Override
	public void valueChange(ValueChangeEvent evt) {
		
		Object value = evt.getNewValue();
		Object source = evt.getSource();
		
		if(source == BPartnerSearchField) {
			
			C_BPartner_ID = 0;
			if(value !=null)
			{
				C_BPartner_ID = ((Integer)value).intValue();	
			}
		}
		else if(source == vehicleSearch)
		{
			vehicle_info_id = 0;
			vehicleTripSearch.setValue(null);
			vehicle_trip_id = 0;
			
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				vehicle_info_id = Integer.parseInt(value.toString());
			}
			if(vehicle_info_id > 0) {
				Env.setContext(Env.getCtx(), m_WindowNo, "vehicle", vehicle_info_id);
				vehicleTripSearch.actionRefresh();
			}
		}	
		else if(source == vehicleTripSearch)
		{
			if (value != null && !"".equals(value) && !"null".equals(value)) {
				vehicle_trip_id = Integer.parseInt(value.toString());
			}
		}
		else if(amtFieldList.contains(source)) {
			
			if(value != null) {
				BigDecimal amt = (BigDecimal) value;
				if(amt.compareTo(Env.ZERO) <= 0) {
					Dialog.error(m_WindowNo, "Error", " Enter a valid amount ");
					return;
				}
				
				addTotal();
			}
		}
	}


	@Override
	public void onEvent(Event event) throws Exception {
		
		Object source = event.getTarget();
		if (source == functionField)
		{
			function_ID=0;
			ListItem listitemWareHouse = functionField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				function_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if (source == locationField)
		{
			location_ID=0;
			ListItem listitemWareHouse = locationField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				location_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if(source == activityField1) 
		{
			segment_ID  = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				segment_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}			
		}
		else if (source == addBtn) {
			
			if(segment_ID <= 0)
			{
				Dialog.error(m_WindowNo, "Error", "Please Select Segment.");
				return;
			}
			if(function_ID <= 0)
			{
				Dialog.error(m_WindowNo, "Error", "Please Select Department.");
				return;
			}
			if(vehicle_info_id <= 0) {
				Dialog.error(m_WindowNo, "Error", "Please Select Vehicle.");
				return;
			}
			if(vehicle_trip_id <= 0) {
				Dialog.error(m_WindowNo, "Error", "Please Select Vehicle Trip.");
				return;
			}
			
			m_selectionList.clear();
			chargeList.clear();
			amtFieldList.clear();
			
			getChargeList();
			if(chargeList.size() > 0) {
				addList();
			} else {
				Dialog.info(m_WindowNo, "Info", " No Charge Found to Display. ");
				return;
			}
		}
		else if (m_selectionList.contains(source)) {
			
			int idx = m_selectionList.indexOf(source);
			Checkbox cb = m_selectionList.get(idx);
			WNumberEditor amtField = amtFieldList.get(idx);
			if(cb.isSelected()) {
				amtField.setReadWrite(true);
			} else {
				
				if(amtField.getValue() != null) {
					
					BigDecimal amt = amtField.getValue();
					total = total.subtract(amt);
					TotalField.setValue(""+total.setScale(2, RoundingMode.HALF_UP));
				}
			
				amtField.setValue(null);
				amtField.setReadWrite(false);				
			}		
		}
		else if (confirmPanel.getButton("Ok").equals(event.getTarget()))
		{
			isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(event.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		
	}
	
	private void addList () {
		
		if(productColRow !=null) {
			productColRow.getChildren().clear();
		}		
		if(productRows !=null) {
			productRows.getChildren().clear();
		}
		if(productRow !=null) {
			productRow.getChildren().clear();
		}
		if(productListPanel !=null) {
			productListPanel.getChildren().clear();
		}
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Charge");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);

		t=new Label("Segment");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Department");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Amount");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);		

		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:98%; width:99%; overflow:auto");
		productListPanel.appendChild(productLayout);
		
		for (int i=0; i<chargeList.size(); i++) {
			addLine(i);
		}
		
		addTotal();
	}
	
	private void addLine(int idx) {
		
		productRow = productRows.newRow();

		if (idx % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		Checkbox selectBox = new Checkbox();
		selectBox.addActionListener(this);
		productRow.appendCellChild(selectBox, 1);
		m_selectionList.add(selectBox);
		
		MCharge ch=new MCharge(Env.getCtx(),chargeList.get(idx),null);
		Label t = new Label(""+ch.getName());
		productRow.appendCellChild(t,2);
		
		if(segment_ID >0) {
			MActivity seg = new MActivity(Env.getCtx(),segment_ID, null);
			t= new Label(""+seg.getName() );
			productRow.appendCellChild(t,2);
		}else {
			t= new Label("");
			productRow.appendCellChild(t,2);
		}
						
		if(function_ID > 0) {
			MElementValue funct =new MElementValue(Env.getCtx(), function_ID, null);
			t= new Label(""+funct.getName() );
			productRow.appendCellChild(t,2);			
		}else {
			t= new Label("");
			productRow.appendCellChild(t,2);
		}
		
		WNumberEditor amtField = new WNumberEditor("amtField", false, false, true, DisplayType.Amount, "");
		amtField.addValueChangeListener(this);
		amtField.setReadWrite(false);
		productRow.appendCellChild(amtField.getComponent(), 1);
		amtFieldList.add(amtField);
	}
	
	private void addTotal() {
		
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalPanel != null) {
			TotalPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		
		grpTotal.setVisible(true);
		grpTotal.appendChild(TotalPanel);
		TotalPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		
		TotalLabel.setStyle("font-weight: bold");
		TotalField.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 7);
		TotalRow.appendCellChild(TotalField.rightAlign(), 1);
		
		total = Env.ZERO;
		for(int i=0; i<m_selectionList.size(); i++) {
			
			Checkbox cb = m_selectionList.get(i);
			if(cb.isSelected()) {
				WNumberEditor amtField = amtFieldList.get(i);
				if(amtField.getValue() != null) {
					BigDecimal amt = amtField.getValue();
					total = total.add(amt);							
				}
			}
		}
		TotalField.setValue(""+total.setScale(2, RoundingMode.HALF_UP));
	}
	
	private void isCheck() {
		
		m_priceList_ID= getSalesPricelistID("Purchase");
		
		if(m_priceList_ID <= 0){
			Dialog.error(m_WindowNo, "Error", "Purchase PriceList Not Found.");
			return;
		}
		c_doctype_id = getDocType_ID("AP Invoice");
		if(c_doctype_id <= 0){
			Dialog.error(m_WindowNo, "Error", "AP Invoice Doctype not found.");
			return;
		}
		
		if(dateInvoicedField.getValue() == null){
			Dialog.error(m_WindowNo, "Error", "Please Enter Invoice Date.");
			return;
		}
		
		if(location_ID <= 0)
		{
			Dialog.error(m_WindowNo, "Error", "Please Select Location.");
			return;
		}
		if(segment_ID <= 0)
		{
			Dialog.error(m_WindowNo, "Error", "Please Select Segment.");
			return;
		}
		if(function_ID <= 0)
		{
			Dialog.error(m_WindowNo, "Error", "Please Select Department.");
			return;
		}
		
		if(C_BPartner_ID <= 0) {
			Dialog.error(m_WindowNo, "Error", "Please Select Business Partner.");
			return;
		}
		
		if(vehicle_trip_id <= 0) {
			Dialog.error(m_WindowNo, "Error", "Please Select Vehicle Trip.");
			return;
		}
		
		if(chargeList.size() <= 0) {
			Dialog.error(m_WindowNo, "Error", "No Record Found.");
			return;
		}
		
		boolean atLeastOneSelected = false;
		for(int i=0; i<m_selectionList.size(); i++) {
			Checkbox cb = m_selectionList.get(i);
			if(cb.isSelected()) {
				WNumberEditor amtField = amtFieldList.get(i);
				if(amtField.getValue() == null) {
					Dialog.error(m_WindowNo, "Error", "Please Enter Amount for Selected Charge.");
					return;
				} else {
					BigDecimal amt = (BigDecimal) amtField.getValue();
					if(amt.compareTo(Env.ZERO) <= 0) {
						Dialog.error(m_WindowNo, "Error", "Please Enter a Valid Amount for Selected Charge.");
						return;
					}
				}
				
				atLeastOneSelected = true;
			}
		}
		if(!atLeastOneSelected) {
			Dialog.error(m_WindowNo, "Error", "No Record Selected.");
			return;
		}
		
		String givenMovementList_msg = "<h3><font color=blue face=verdana> Are you sure want to confirm?</font></h3>";

		try {
			Dialog.ask(m_WindowNo, givenMovementList_msg, new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							cmd_save();
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				}
			});
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}
	
	private void cmd_save() {
		
		Boolean isCommit = true;
		String info = "";
		
		boolean IsSOTrx=true;
		MDocType dt = new MDocType(Env.getCtx(),c_doctype_id,null);
		if(dt.getDocBaseType().equals("API"))
			IsSOTrx=false;

		Timestamp DateInv = (Timestamp) dateInvoicedField.getValue();
		
		try {
			trx = Trx.get(Trx.createTrxName("WTripExpenseEntry"), true);
			trx.start();
			
			if (trx.isActive()) {
				
				MInvoice inv=new MInvoice(Env.getCtx(), 0, trx.getTrxName());	      			
      			inv.setAD_Org_ID(AD_Org_ID);	
      			inv.setIsSOTrx(IsSOTrx); 
      			inv.setC_BPartner_ID(C_BPartner_ID);
      			inv.setDocStatus(MInvoice.DOCSTATUS_Drafted);
      			inv.setDocAction(MInvoice.DOCACTION_Complete);
      			inv.setM_PriceList_ID(m_priceList_ID);
      			inv.setDateAcct(DateInv);
      			inv.setDateInvoiced(DateInv);
      			inv.setC_DocType_ID(c_doctype_id);
      			inv.setC_Currency_ID(322);  			
      			inv.setUser2_ID(location_ID);
      			if(descField.getValue() != null)
      				inv.setDescription(descField.getValue());
      			if(AD_User_ID == 0)
						inv.setAD_User_ID(1000000);
				else
					inv.setAD_User_ID(AD_User_ID);
      			
      			boolean isSaveInv = inv.save();
				if (!isSaveInv) {
					isCommit = false;
					info = info + "Sales Invoice not saved";
				} else {
					info = info + "Invoice Created Successfully. Invoice Doc: "+inv.getDocumentNo();
				}
      			
				int lineNo = 10;
				for(int i=0; i<m_selectionList.size() && isCommit; i++) {
					Checkbox cb = m_selectionList.get(i);
					if(cb.isSelected()) {
						
						int c_charge_id = chargeList.get(i);
						MCharge ch = new MCharge(Env.getCtx(), c_charge_id, trx.getTrxName());
						WNumberEditor amtField = amtFieldList.get(i);
						BigDecimal amt = amtField.getValue();
						
						MInvoiceLine mInvoiceLine=new MInvoiceLine(Env.getCtx(),0, trx.getTrxName());	      				
	      				mInvoiceLine.setC_Invoice_ID(inv.get_ID());
	      				mInvoiceLine.setC_Charge_ID(c_charge_id);
	      				mInvoiceLine.setQtyInvoiced(Env.ONE);
	      				mInvoiceLine.setQtyEntered(Env.ONE);
	      				mInvoiceLine.setPriceActual(amt);
	      				mInvoiceLine.setPriceEntered(amt);
	      				mInvoiceLine.setPriceList(amt);
	      				mInvoiceLine.setPriceLimit(amt);
	      				mInvoiceLine.setLine(lineNo);
	      				mInvoiceLine.set_ValueOfColumn("Vehicle_Trip_ID", vehicle_trip_id);   				
	    				mInvoiceLine.setC_Activity_ID(segment_ID);
	    				mInvoiceLine.setUser1_ID(function_ID);
	      				
	      				boolean isSave_InvLine=mInvoiceLine.save();
	      				
	      				if(!isSave_InvLine){
  							info=info+"Invoice Line Not Saved for Charge : "+ch.getName();
  							isCommit = false;
  						} 			
	      				lineNo = lineNo+10;
					}
				}
			}
			else {
				isCommit = false;
			}
			
			if(!isCommit) {
				trx.rollback();
				info = info + "Transaction Rolled Back. Could not save.";
				Dialog.error(m_WindowNo, "Message", info);
			} else {
				trx.commit();
				clearAll();
				Dialog.info(m_WindowNo, "Message", info);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			trx.rollback();
			info = info + " Transaction Rolled Back. Could not save.";
			Dialog.error(m_WindowNo, "Message", info);
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}	
	}
	
	private void clearAll() {
		
		dateInvoicedField.setValue(new Timestamp(System.currentTimeMillis()));
		location_ID = 0;
		locationField.setValue(null);
		segment_ID = 0;
		activityField1.setValue(null);
		function_ID = 0;
		functionField.setValue(null);
		C_BPartner_ID = 0;
		BPartnerSearchField.setValue(null);
		vehicle_info_id = 0;
		vehicleSearch.setValue(null);
		vehicle_trip_id = 0;
		vehicleTripSearch.setValue(null);
		descField.setValue(null);
		
		grpSelectProd.setVisible(false);
		grpTotal.setVisible(false);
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
	
	private KeyNamePair[] getLocation()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User2_ID  "
					+ "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID="+AD_Client_ID+") "
						+ extq;	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getfunction()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User1_ID from T_Function where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User1_ID  "
					+ "      from  T_Function where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID="+AD_Client_ID+")"
						+ extq
						+ " ";	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment "
				+ "where isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_Activity_ID in( select C_Activity_ID  "
					+ "      from  T_Segment where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID 
					+ " and ad_org_ID = "+AD_Org_ID
					+" ) ";
		}
		
		String sql = "" + "SELECT C_Activity_ID,name "
				+ " FROM  C_Activity  " 
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID 
				+" and (AD_Org_ID = " + AD_Org_ID+" or AD_Org_ID=0)"
				+ extq	
				+ " ORDER BY name";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private void getChargeList() {
		
		String sql = "select c_charge_id from c_charge where IsFleetChargeExp='Y' and isActive='Y'";
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				chargeList.add(rs.getInt(1));
			} 
			rs.close();
			pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
	}
	
	private int getSalesPricelistID(String name) {
		int pricelist_ID=0; 
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " SELECT M_PriceList_ID FROM M_PriceList "
				+ " WHERE name = '"+name+"' "
				+ "AND AD_Client_ID ="+AD_Client_ID
						+ " and isActive ='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				pricelist_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return pricelist_ID;
	}
	
	private int  getDocType_ID(String name){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int docType_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append(
				"SELECT C_DocType_ID "
				+ " FROM C_DocType WHERE name = '"+name+"' "
				+" and ad_client_id= "+AD_Client_ID
				+ " and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				docType_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return docType_ID;
	}


}
