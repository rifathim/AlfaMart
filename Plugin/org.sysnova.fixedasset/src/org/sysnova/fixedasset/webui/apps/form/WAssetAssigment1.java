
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
 * 
 * @work- This form for Internal Use Inventory Entry
 * 
 * @author Shusmita
 * 
 * @Sysnova Information Systems Limited
 * 
 * @version v 1.0   Jun 27 , 2018
*/

package org.sysnova.fixedasset.webui.apps.form;
//package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;

import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WStringEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAssetAcct;
import org.compiere.model.MAssetTransfer;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;

import org.compiere.print.ReportEngine;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;

import org.sysnova.fixedasset.factory.AssetAssigment;
import org.sysnova.fixedasset.webui.editor.*;
import org.sysnova.fixedasset.model.MAssetTransferEXT;
import org.sysnova.fixedasset.model.X_T_Asset_Transfer_History;
//import org.sysnova.model.X_T_Asset_Transfer_History;

import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Listcell;
import org.zkoss.zul.Listhead;
import org.zkoss.zul.Listheader;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
//import org.compiere.model.*;

import bsh.util.Util;

public class WAssetAssigment1 extends CustomViewFormFactory
implements IFormController, EventListener, ValueChangeListener {
//public class WAssetAssigment1 extends AssetAssigment
//		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Product to create BOMs from */
	private MProduct m_product;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WAssetAssigment1.class);

	Trx trx = null;
	private String m_trxName = null;
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	
	private Label apersonLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpAssetTransfer = new Groupbox();
	private Label pic = new Label("Powered By: ");
	
	private int AD_Org_ID = 0;
	private int C_Activity_ID = 0;
	private int M_ProductCategory_ID = 0;
	private int A_Asset_Group_ID = 0;
	private int HR_Employee_ID = 0;
	private int InventoryNo = 0;



	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	int statusID = 0;
//	boolean isSave = false;
	int AD_Client_ID = 0;
	int orgID = 0;


//////////////////
	private Label RSLabel = new Label();
	int M_RMAType_ID = 0;
	int m_Movement_ID = 0;
	int m_product_id = 0;
	int AD_User_ID = 0;

	int type_id = 0;	
	
	private Label assetNoLabel = new Label("Asset No");
	private Textbox assetNoField = new Textbox();

	private Label APersonLabel = new Label("Assign Person");
	private Listbox APersonField = new Listbox();
	
	private Label GroupLabel = new Label("Group");
	private Listbox GroupField = new Listbox();
	
	private Label CategoryLabel = new Label("Category");
	private Listbox CategoryField = new Listbox();
	
	private Label CCenterLabel = new Label("Cost Center");
	private Listbox CCenterField = new Listbox();
	
	private Button searchBtn = new Button("Search");
	
	private int orgFieldValue = 0;
	private int assetNo = 0;
	private int transferOrgID = 0;
	// NEW VARIABLES FOR ASSET LINES - ADD THESE
	private ArrayList m_assetTransferLineList = new ArrayList(); // Store asset line data
	private ArrayList<Listbox> m_transferPersonListboxList = new ArrayList<Listbox>();
	private ArrayList<Listbox> m_transferCostCenterListboxList = new ArrayList<Listbox>();
	private ArrayList<WDateEditor> m_transferDateEditorList = new ArrayList<WDateEditor>();
	private ArrayList<Listbox> m_requisitionListboxList = new ArrayList<Listbox>();
	private ArrayList<Listbox> m_transferOrgListboxList = new ArrayList<Listbox>();
	private ArrayList<Checkbox> m_assetSelectList = new ArrayList<Checkbox>();
	
	private Grid assetTransferLineGrid = new Grid(); // Grid to display asset lines
	private Rows assetTransferLineRows = assetTransferLineGrid.newRows(); // Rows for the grid
	private Row assetTransferLineTopRow = null;
	private int assetTransferLineCount = 0;
	private double assetLineHeaderWidth = 0;
			
	public WAssetAssigment1() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");

			if (StatusID == 0) {
				String sms = "Login with * Organization";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;

			} else {
				createSelectionPanel();
			}
			// Center
			createMainPanel();
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
	        
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init
	
	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		//
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);


		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// 17 June 09
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {

				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
//				System.out.println("AD_Org_ID 1: " + AD_Org_ID);
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}
			}
		}

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			status_id = 1;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);

	} // dynParameter	

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Organization");

		dateLabel.setText("Login Date");


//		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
//		row1.setStyle(
//		        "background-color:#ccdaeb; " +           // White
//		        "border-bottom:1px solid #e0e0e0"
//		    );
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		//Organization
		//orgLabel.setStyle("font-weight:bold");
		orgLabel.setStyle("font-weight:bold;color: #FB2C36");
		orgField.setReadWrite(true);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 1);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		
		//Cost Center
		CCenterField.setMold("select");
		CCenterField.setName("selectionCostCenter");
		
		KeyNamePair[] CCenterKeyNamePair = getCostCenter();
		for(int i = 0; i < CCenterKeyNamePair.length; i++) {
			CCenterField.appendItem(CCenterKeyNamePair[i].getName(), CCenterKeyNamePair[i]);
		}

		row1.appendCellChild(CCenterLabel, 1);
		CCenterLabel.setStyle("font-weight:bold");
		row1.appendCellChild(CCenterField, 1);
		CCenterField.setWidth("200px");
		CCenterField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(CCenterField, "100%");
		
		//Category
		KeyNamePair[] CategoryKeyNamePair = getCategory();
		CategoryField.setMold("select");
		CategoryField.setName("selectionCategory");
		
		for(int i = 0; i < CategoryKeyNamePair.length; i++) {
			CategoryField.appendItem(CategoryKeyNamePair[i].getName(), CategoryKeyNamePair[i]);
		}

		row1.appendCellChild(CategoryLabel, 1);
		CategoryLabel.setStyle("font-weight:bold");
		row1.appendCellChild(CategoryField, 1);
		CategoryField.setWidth("200px");
		CategoryField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(CategoryField, "100%");
		
		//GP
		KeyNamePair[] GroupKeyNamePair = getGroup();
		GroupField.setMold("select");
		GroupField.setName("selectionGroup");

		for (int i = 0; i < GroupKeyNamePair.length; i++) {
			GroupField.appendItem(GroupKeyNamePair[i].getName(), GroupKeyNamePair[i]);
		}
		row1.appendCellChild(GroupLabel, 1);
		GroupLabel.setStyle("font-weight:bold");
		row1.appendCellChild(GroupField, 1);
		GroupField.setWidth("200px");
		GroupField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(GroupField, "100%");


		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");// #E6E6FA
		
		// APerson
		KeyNamePair[] APersonKeyNamePair = getAPerson();
		APersonField.setMold("select");
		APersonField.setName("selectionAperson");

		for (int i = 0; i < APersonKeyNamePair.length; i++) {
			APersonField.appendItem(APersonKeyNamePair[i].getName(), APersonKeyNamePair[i]);
		}
		row1.appendCellChild(APersonLabel, 1);
		APersonLabel.setStyle("font-weight:bold");
		row1.appendCellChild(APersonField, 1);
		APersonField.setWidth("200px");
		APersonField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(APersonField, "100%");


		assetNoLabel.setStyle("font-weight:bold");
		row1.appendCellChild(assetNoLabel, 1);
		row1.appendCellChild(assetNoField, 1);
		assetNoField.addEventListener(Events.ON_OK, this);
		ZKUpdateUtil.setWidth(assetNoField, "100%");
		
	    
	    searchBtn.setStyle("font-weight:bold; color: blue; width: 100px;");
	    searchBtn.addEventListener(Events.ON_CLICK, this);  // Add click listener
	    row1.appendCellChild(searchBtn, 1);
	    ZKUpdateUtil.setWidth(searchBtn, "100%");
					
		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private Groupbox pictur = new Groupbox();
	private Label sysnova = new Label("sysnova");
	
	
	/*
	 This function first clears everything on the screen so it can build a fresh layout.
	 It also resets the list that stores asset lines so old data doesn’t appear again.
	 Then it builds the top part of the page where the user selects the Organization, Date, and Assign Person.
	 After that, it prepares the main area where asset lines will be shown.
	 Finally, it adds the branding section at the bottom, displaying “Powered By” and “Sysnova” for visual identity.
	 * */

	private void createMainPanel() {

		form.getChildren().clear();
		
		m_assetTransferLineList.clear();

		//Styles the top area where organization, assign person, date, description fields appear
		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; background:#FAF0E6;overflow:auto"); //#ccffff
		form.appendChild(grpSelectionPanel);

		//This panel is where asset lines will appear
		grpAssetTransfer.setStyle("height:75%; width:99%; top:15%;  position:absolute;  overflow:hidden");
		form.appendChild(grpAssetTransfer);

		//Creates a small box with a label “Powered By:”
		pictur.setStyle(
				"height:5%; width:25%;top:90.5%; position:absolute; background: #ccffff;left:2.5%; overflow:auto");
		pic.setStyle(" width:100%; position:absolute;top:20%;font-size: 12px");
		pictur.appendChild(pic);

		sysnova.setStyle(" width:100%; position:absolute;top:10%; left:43%;  font-size: 18px");
		pictur.appendChild(sysnova);

		//Positions the OK/Cancel button panel
		confirmPanel.setStyle("height:30px; width:12.5%; top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		// form.setBorder("normal");

	} // createMainPanel
	
	/**
	 * Create Asset Line Panel - Similar to shipMentPanel in WInventoryAdjustment
	 */
	private void createAssetTransferLinePanel() {

		m_assetSelectList.clear();
	    m_transferPersonListboxList.clear();
	    m_transferCostCenterListboxList.clear();
	    m_transferDateEditorList.clear();
	    m_transferOrgListboxList.clear();	    
	    assetTransferLineCount = 0;
	    
	    if (assetTransferLineGrid.getRows() != null) {
	        assetTransferLineGrid.getRows().getChildren().clear();
	    }
	    if (assetTransferLineRows != null) {
	        assetTransferLineRows.getChildren().clear();
	    }
//	    if(assetTransferLineTopRow.getChildren() != null) {
//	    	assetTransferLineTopRow.getChildren().clear();
//	    }
		
	    Panel containerPanel = new Panel();
	    containerPanel.setStyle("width:100%; height:100%; position:absolute");
	    grpAssetTransfer.appendChild(containerPanel);
	    
	    Panel headerPanel = new Panel();
	    headerPanel.setStyle(
	        "width:" + assetLineHeaderWidth + "%; height:40px; position:absolute; top:0; left:0; " +
	        "background:#e0f0ff; z-index:10; overflow:hidden"
	    ); //border-bottom:2px solid #0066cc;

	    containerPanel.appendChild(headerPanel);
		
	    // Header Grid
	    Grid headerGrid = new Grid();
	    headerGrid.setStyle("width:100%");
	    headerPanel.appendChild(headerGrid);
	    Rows headerRows = headerGrid.newRows();
	    Row headerRow = headerRows.newRow();
	    //headerRow.setStyle("background-color:#e0f0ff; font-weight:bold");
	    headerRow.setStyle("background-color: #6d98bc ;color:white; font-weight:bold; border-bottom:none");
		
	    
		// ADD THIS - Select checkbox column header
	    Label t = new Label("Select");
	    //t.setStyle("font-weight:bold;color:blue");
	    t.setStyle("font-weight: bold;color:white");
	    headerRow.appendCellChild(t, 1);

		
		t = new Label("Organization");
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 3);
		
		t = new Label("Asset NO");
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 3);
		
		t = new Label("Details");
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 5);
		
		t = new Label("Asset Group");
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 2);
		
		t = new Label("Asset Category");
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 2);
		
		t = new Label("Last Transfer Date");
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 3);
		
		t = new Label("Custodian");////Custodian and AssignPerson almost same
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 2);
		
		t = new Label("Cost Center");
		t.setStyle("font-weight: bold;color:white");
		headerRow.appendCellChild(t, 2);
		
		t = new Label("Transfer Organization");
		t.setStyle("font-weight:bold;color:blue;background-color: #e8f5e8; border: 1px solid #4CAF50;");
		headerRow.appendCellChild(t, 3);
		
		t = new Label("Transfer Person");
		t.setStyle("font-weight:bold;color:blue;background-color: #e8f5e8; border: 1px solid #4CAF50;");
		headerRow.appendCellChild(t, 3);
		
		t = new Label("Transfer Cost Center");
		t.setStyle("font-weight:bold;color:blue;background-color: #e8f5e8; border: 1px solid #4CAF50;");
		headerRow.appendCellChild(t, 3);
		
		t = new Label("Transfer Date");
		t.setStyle("font-weight:bold;color:blue;background-color: #e8f5e8; border: 1px solid #4CAF50;");
		headerRow.appendCellChild(t, 3);
		
		t = new Label("Requisition");
		t.setStyle("font-weight:bold;color:blue;background-color: #e8f5e8; border: 1px solid #4CAF50;");
		headerRow.appendCellChild(t, 3);
		
		// BODY PANEL - Scrollable
	    Panel bodyPanel = new Panel();
	    bodyPanel.setStyle(
	        "width:100%; position:absolute; top:10%; border-bottom:none; left:0; " +
	        "overflow-y:auto; overflow-x:hidden; height:85%;"  // Scrollable vertically only
	    );

	    containerPanel.appendChild(bodyPanel);
	    
	    // Body Grid - This is where data rows will go
	    assetTransferLineGrid = new Grid();
	    assetTransferLineGrid.setStyle("width:100%");
	    bodyPanel.appendChild(assetTransferLineGrid);
	    assetTransferLineRows = assetTransferLineGrid.newRows();
		
	} // createAssetTransferLinePanel
	
	/**
	 * Display Asset Line - Similar to shipmentproductDisplay in WInventoryAdjustment
	 * @param assetLine Vector containing asset data
	 */
	
	private void displayAssetLine(Vector assetTransferLine, int index) {
		
		int org_id = (Integer) assetTransferLine.get(0);
		String inventoryNo = (String) assetTransferLine.get(1);
		int asset_id = (Integer) assetTransferLine.get(2);
		int asset_group_id = (Integer) assetTransferLine.get(3);
		int category_id = (Integer) assetTransferLine.get(4);
		String assignDate = (String) assetTransferLine.get(5);
		int hr_employee_id = (Integer) assetTransferLine.get(6);
		int costcenter_id = (Integer) assetTransferLine.get(7);
				
        String org_name = "";
        if(org_id > 0) {        	
        	Object[] Object = getIDandNameByID("AD_Org", "Name", org_id);
        	org_name = (String) Object[1];
        }
        
        String asset_name = "";
        if(asset_id > 0) {        	
        	Object[] Object = getIDandNameByID("a_asset", "Name", asset_id);
        	asset_name = (String) Object[1];
        }
        
        String group_name = "";
        if(asset_group_id > 0) {        	
        	Object[] Object = getIDandNameByID("a_asset_group", "Name", asset_group_id);
        	group_name = (String) Object[1];
        }
        String category_name = "";
        if(category_id > 0) {        	
        	Object[] Object = getIDandNameByID("m_product_category", "Name", category_id);
        	category_name = (String) Object[1];
        }
        String assign_person = "";
        if(hr_employee_id > 0) {
        	assign_person = getAssignPersonName(hr_employee_id); 
        }
        String costcenter_name = "";
        if(costcenter_id > 0) {        	
        	Object[] Object = getIDandNameByID("c_activity", "Name", costcenter_id);
        	costcenter_name = (String) Object[1];
        }
		assetTransferLineTopRow = assetTransferLineRows.newRow();
		
		 // ADD THIS - Create checkbox for selection
	    Checkbox selectBox = new Checkbox();
	    selectBox.setChecked(false);
	    selectBox.setName("select_" + inventoryNo);  // Unique identifier
	    m_assetSelectList.add(selectBox);  // Store reference
	    
	    assetTransferLineTopRow.appendCellChild(selectBox, 1);		    
		// Line Number
		assetTransferLineCount++;
		
		if (assetTransferLineCount % 2 == 1) {
//		    assetTransferLineTopRow.setStyle(
//		        "background-color:#ffffff; " +           // White
//		        "border-bottom:1px solid #e0e0e0"
//		    );
		    assetTransferLineTopRow.setStyle("border-width:0.1px;background:#F0F8FF");
		} else {
//		    assetTransferLineTopRow.setStyle(
//		        "background-color:#ccdaeb; " +           // Very light gray f9f9f9
//		        "border-bottom:1px solid #e0e0e0"
//		    );
		    assetTransferLineTopRow.setStyle("border-width:0.1px;background: #F5F5F5");
		}
		
//		assetTransferLineTopRow.appendCellChild(new Label(String.valueOf(assetTransferLineCount)), 1);
			
		assetTransferLineTopRow.appendCellChild(new Label(org_name != null ? org_name : ""), 3);
		assetTransferLineTopRow.appendCellChild(new Label(inventoryNo != null ? inventoryNo : ""), 3);
		assetTransferLineTopRow.appendCellChild(new Label(asset_name != null ? asset_name : ""), 5);
		assetTransferLineTopRow.appendCellChild(new Label(group_name != null ? group_name : ""), 2);
		assetTransferLineTopRow.appendCellChild(new Label(category_name != null ? category_name : ""), 2);
		
		// FIX: Format date to show only date part (no time)
	    String displayDate = "";
	    if (assignDate != null && !assignDate.trim().isEmpty()) {
	        try {
	            // Parse the date and format to show only date
	            Timestamp ts = Timestamp.valueOf(assignDate);
	            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
	            displayDate = dateFormat.format(ts);
	        } catch (Exception e) {
	            // If parsing fails, use original string
	            displayDate = assignDate;
	        }
	    }
	    assetTransferLineTopRow.appendCellChild(new Label(displayDate), 2);
//		assetTransferLineTopRow.appendCellChild(new Label(assignDate != null ? assignDate : ""), 2);
		assetTransferLineTopRow.appendCellChild(new Label(assign_person != null ? assign_person : ""), 2);
		assetTransferLineTopRow.appendCellChild(new Label(costcenter_name != null ? costcenter_name : ""), 2);
		
		// ORGANIZATION LISTBOX
	    MLookup orgLookup = (MLookup) orgField.getLookup();
	    
	    Listbox transferOrgListbox = new Listbox();
	    transferOrgListbox.setMold("select");
	    transferOrgListbox.setWidth("100%");
	    transferOrgListbox.setName("transferOrg_" + inventoryNo);
	    transferOrgListbox.setStyle("background-color: #e8f5e8; border: 1px solid #4CAF50;"); // Light green
	    transferOrgListbox.appendItem("Select Org", new KeyNamePair(0, ""));
	    
//	    for (int i = 0; i < orgLookup.getSize(); i++) {
//	        Object obj = orgLookup.getElementAt(i);
//	        if (obj instanceof KeyNamePair) {
//	            KeyNamePair knp = (KeyNamePair) obj;
//	            transferOrgListbox.appendItem(knp.getName(), knp);
//
//	            if (org != null && knp.getName().equals(org)) {
//	            	transferOrgListbox.setSelectedIndex(i + 1); // +1 because of empty option
//	            }
//	        }
//	    }
	    for (int i = 0; i < orgLookup.getSize(); i++) {
	        Object obj = orgLookup.getElementAt(i);
	        if (obj instanceof KeyNamePair) {
	            KeyNamePair knp = (KeyNamePair) obj;
	            if (knp.getName() == null || knp.getName().trim().isEmpty() || knp.getKey() <= 0) {
	                continue;
	            }
	            transferOrgListbox.appendItem(knp.getName(), knp);
	        }
	    }
	    transferOrgListbox.setSelectedIndex(0);
	    m_transferOrgListboxList.add(transferOrgListbox);
	    transferOrgListbox.setEnabled(false);
	    assetTransferLineTopRow.appendCellChild(transferOrgListbox, 3);
		
		
		// CREATE TRANSFER PERSON LISTBOX
	    Listbox transferPersonListbox = new Listbox();
	    transferPersonListbox.setMold("select");
	    transferPersonListbox.setWidth("100%");
	    transferPersonListbox.setName("transferPerson_" + inventoryNo);
	    transferPersonListbox.setStyle("background-color: #e8f5e8; border: 1px solid #4CAF50;");
	    
	    // Get transfer person options from database
	    KeyNamePair[] transferPersonOptions = getTransferPerson(transferOrgID);	    
	    transferPersonListbox.appendItem("Select Person", new KeyNamePair(0, ""));
	    for (int i = 0; i < transferPersonOptions.length; i++) {
	    	KeyNamePair knp = transferPersonOptions[i];
	        if (knp.getName() == null || knp.getName().trim().isEmpty() || knp.getKey() <= 0) {
	            continue;
	        }
	        transferPersonListbox.appendItem(transferPersonOptions[i].getName(), transferPersonOptions[i]);
	    }    
	    // Store listbox reference
	    m_transferPersonListboxList.add(transferPersonListbox); 
	    transferPersonListbox.setEnabled(false);
	    assetTransferLineTopRow.appendCellChild(transferPersonListbox, 3);
	    
	    // Transfer Costcenter
	    Listbox transferCostCenterListbox = new Listbox();
	    transferCostCenterListbox.setMold("select");
	    transferCostCenterListbox.setWidth("100%");
	    transferCostCenterListbox.setName("transferCostcentr" + inventoryNo);
	    transferCostCenterListbox.setStyle("background-color: #e8f5e8; border: 1px solid #4CAF50;");
	    
	    // Get transfer person options from database
	    KeyNamePair[] transferCostcenterList = getTransferCostCenter();
	    transferCostCenterListbox.appendItem("Select Costcenter", new KeyNamePair(0, ""));
	    for (int i = 0; i < transferCostcenterList.length; i++) {
	    	KeyNamePair knp = transferCostcenterList[i];
	        if (knp.getName() == null || knp.getName().trim().isEmpty() || knp.getKey() <= 0) {
	            continue;
	        }
	    	transferCostCenterListbox.appendItem(transferCostcenterList[i].getName(), transferCostcenterList[i]);
	    }    
	    m_transferCostCenterListboxList.add(transferCostCenterListbox);
	    transferCostCenterListbox.setEnabled(false);
	    assetTransferLineTopRow.appendCellChild(transferCostCenterListbox, 3);
	    
	    
	    WDateEditor transferDateEditor = new WDateEditor();
	    transferDateEditor.setMandatory(false);
	    transferDateEditor.setReadWrite(false);
	    transferDateEditor.getComponent().setStyle("background-color: #e8f5e8; border: 1px solid #4CAF50;");
	    
	    // Set default value to current date
	    transferDateEditor.setValue(new Timestamp(System.currentTimeMillis()));
	    m_transferDateEditorList.add(transferDateEditor);
	    assetTransferLineTopRow.appendCellChild(transferDateEditor.getComponent(), 3);
	    
	    //Requisition
	    Listbox requisitionListbox = new Listbox();
	    requisitionListbox.setMold("select");
	    requisitionListbox.setWidth("100%");
	    requisitionListbox.setName("requisition" + inventoryNo);
	    requisitionListbox.setStyle("background-color: #e8f5e8; border: 1px solid #4CAF50;");
	    KeyNamePair[] requisitionList = getRequisition(0, 0);
	    requisitionListbox.appendItem("Requisition", new KeyNamePair(0, ""));
	    for (int i = 0; i < requisitionList.length; i++) {
	    	KeyNamePair knp = requisitionList[i];
	        if (knp.getName() == null || knp.getName().trim().isEmpty() || knp.getKey() <= 0) {
	            continue;
	        }
	        requisitionListbox.appendItem(requisitionList[i].getName(), requisitionList[i]);
	    }    
	    m_requisitionListboxList.add(requisitionListbox);
	    requisitionListbox.setEnabled(false);
	    assetTransferLineTopRow.appendCellChild(requisitionListbox, 3);
	    
	    updateTransferPerson(selectBox, transferOrgListbox, transferPersonListbox, transferCostCenterListbox, transferDateEditor, requisitionListbox, index);

	    
	} // displayAssetLine
	
	private void updateTransferPerson(Checkbox selectBox, Listbox transferOrgListbox,
			Listbox transferPersonListbox,
			Listbox transferCostCenterListbox,
			WDateEditor transferDateEditor,
			Listbox requisitionListbox,
			int index) {

		selectBox.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	        @Override
	        public void onEvent(Event event) throws Exception {
	                        
	        	boolean isChecked = selectBox.isChecked();	           
	            transferOrgListbox.setEnabled(isChecked);
	            transferPersonListbox.setEnabled(isChecked);
	            transferCostCenterListbox.setEnabled(isChecked);
	            transferDateEditor.setReadWrite(isChecked);
	            requisitionListbox.setEnabled(isChecked);

	        }
	    });
				
	    transferOrgListbox.addEventListener(Events.ON_SELECT, new EventListener<Event>() {
	        @Override
	        public void onEvent(Event event) throws Exception {	            

	            int selectedOrgID = 0;
	            Listitem item = transferOrgListbox.getSelectedItem();
	            if (item != null) {
	                Object value = item.getValue();
	                if (value instanceof KeyNamePair) {
	                    selectedOrgID = ((KeyNamePair) value).getKey();
	                } else if (value instanceof Integer) {
	                    selectedOrgID = (Integer) value;
	                }
	            }
	         
	            transferPersonListbox.removeAllItems();
	            transferPersonListbox.appendItem("Select Person", new KeyNamePair(0, ""));

	            if (selectedOrgID > 0) {
	                KeyNamePair[] transferPersonKeyNamePair = getTransferPerson(selectedOrgID);
	                for (int i = 0; i < transferPersonKeyNamePair.length; i++) {
	                    KeyNamePair knp = transferPersonKeyNamePair[i];
	                    if (knp.getName() == null || knp.getName().trim().isEmpty() || knp.getKey() <= 0) {
	                        continue;
	                    }
	                    transferPersonListbox.appendItem(knp.getName(), knp);
	                }
	            }
	            
	            Vector l = (Vector) m_assetTransferLineList.get(index);
	            int product_id = (int) l.get(8);
	            requisitionListbox.removeAllItems();
	            requisitionListbox.appendItem("Select Person", new KeyNamePair(0, ""));

	            if (selectedOrgID > 0 && product_id > 0) {
	                KeyNamePair[] requisitionKeyNamePair = getRequisition(selectedOrgID, product_id);
	                for (int i = 0; i < requisitionKeyNamePair.length; i++) {
	                    KeyNamePair knp = requisitionKeyNamePair[i];
	                    if (knp.getName() == null || knp.getName().trim().isEmpty() || knp.getKey() <= 0) {
	                        continue;
	                    }
	                    requisitionListbox.appendItem(knp.getName(), knp);
	                }
	            }
	        }
	    });
	}
	
    ////get id and name when user select
	private Object[] getIDandNameByID(String table, String column, int ID) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int id = 0;
		String name = "";
	    String sql = "SELECT " + table + "_ID," + column + " FROM " + table + " WHERE isActive='Y' AND AD_Client_ID = ?"
		          + " AND " + table + "_ID = ?";
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	    	pstmt = DB.prepareStatement(sql, null);
	    	pstmt.setInt(1, AD_Client_ID);
			pstmt.setInt(2, ID);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
				name = rs.getString(2);
				return new Object[] {id, name};

			}
			rs.close();
			pstmt.close();
	    }catch(Exception e) {
	    	log.log(Level.SEVERE, sql, e);
			
	    }
	    return new Object[] {id, name};
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source == CCenterField) {
			C_Activity_ID = 0;
			ListItem listitemType = CCenterField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				C_Activity_ID = Integer.valueOf(typeFieldvalue + "").intValue();
			}
		}
		else if (source == CategoryField) {
			M_ProductCategory_ID = 0;
			ListItem listitemType = CategoryField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				M_ProductCategory_ID = Integer.valueOf(typeFieldvalue + "").intValue();
			}
		}
		else if (source == GroupField) {
			A_Asset_Group_ID = 0;
			ListItem listitemType = GroupField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				M_ProductCategory_ID = Integer.valueOf(typeFieldvalue + "").intValue();
			}
		}
		else if (source == APersonField) {
			HR_Employee_ID = 0;
			ListItem listitemType = APersonField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				HR_Employee_ID = Integer.valueOf(typeFieldvalue + "").intValue();
			}

		} else if(source == assetNoField) {
			InventoryNo = 0;
			try {
				String value = assetNoField.getValue();
				InventoryNo = (value != null && !value.isEmpty()) ? Integer.parseInt(value) : 0;
			} catch (Exception e2) {
				// TODO: handle exception
			}
			
		} else if(source == searchBtn) {
			handleSearch();
		}
		
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			check();

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}
	
	/**
	 * check data is correct or not
	 */
	private void check() {
	    // Get selected assets
	    ArrayList<Integer> selectedIndices = new ArrayList<Integer>();
	    
	    for (int i = 0; i < m_assetSelectList.size(); i++) {
	        Checkbox cb = m_assetSelectList.get(i);
	        if (cb.isChecked()) {
	            selectedIndices.add(i);
	        }
	    }
//	    System.out.println("m_transferPersonListboxList: " + m_transferPersonListboxList.size());
//	    System.out.println("m_transferCostCenterListboxList: " + m_transferCostCenterListboxList.size());
//	    System.out.println("m_transferDateEditorList: " + m_transferDateEditorList.size());
//	    System.out.println("m_transferOrgListboxList: " + m_transferOrgListboxList.size());
//	    System.out.println("m_assetSelectList: " + m_assetSelectList.size());
	    
	    if (selectedIndices.isEmpty()) {
	        FDialog.warn(m_WindowNo, form, "No Selection", "Please select at least one Asset to Transfer");
	        return;
	    }
	    
	    for (int i = 0; i < selectedIndices.size(); i++) {
	        int rowIndex = selectedIndices.get(i);
	        	        
	        Vector line = (Vector) m_assetTransferLineList.get(rowIndex);
	        String inventoryNo = (String) line.get(1);
	        int asset_id = (Integer) line.get(2);
	        
	        Vector accountList = getAllAccountByAssetID(asset_id);
	        if(accountList == null || accountList.size() != 5) {
	        	String htmlMessage = "<html>"
            	        + "<div style='font-family: Arial, sans-serif; padding: 5px;'>"
            	        + "<span style='color: #D97706; font-size: 14px; font-weight: bold;'>⚠ Missing Account</span>"
            	        + "<br/><br/>"
            	        + "<span style='color: #374151;'>All the related Account are not found for Asset:</span>"
            	        + "<br/>"
            	        + "<span style='color: #DC2626; font-weight: bold;'>" + asset_id + "</span>"
            	        + "<br/>"
            	        + "<span style='color: #6B7280; font-size: 11px;'>(Row " + (rowIndex + 1) + ")</span>"
            	        + "</div>"
            	        + "</html>";
            	FDialog.warn(m_WindowNo, form, "", htmlMessage);
            	return;
	        }else {
//	        	System.out.println("assetAcct:" + accountList.get(0));
//	        	System.out.println("A_Accumdepreciation_Acct:" + accountList.get(1));
//	        	System.out.println("A_Depreciation_Acct:" + accountList.get(2));
//	        	System.out.println("A_Disposal_Revenue_Acct:" + accountList.get(3));
//	        	System.out.println("A_Disposal_Loss_Acct:" + accountList.get(4));	        	
	        }
	        int schemaID = getAcctSchemaID();
	        if(schemaID <= 0) {
	        	String htmlMessage = "<html>"
            	        + "<div style='font-family: Arial, sans-serif; padding: 5px;'>"
            	        + "<span style='color: #D97706; font-size: 14px; font-weight: bold;'>⚠ Missing Account Schema</span>"
            	        + "<br/><br/>"
            	        + "<span style='color: #374151;'>The Account Schema is not found for Asset:</span>"
            	        + "<br/>"
            	        + "<span style='color: #DC2626; font-weight: bold;'>" + asset_id + "</span>"
            	        + "<br/>"
            	        + "<span style='color: #6B7280; font-size: 11px;'>(Row " + (rowIndex + 1) + ")</span>"
            	        + "</div>"
            	        + "</html>";
            	FDialog.warn(m_WindowNo, form, "", htmlMessage);
            	return;
	        }
	        
	        int assetAcctID = getAssetAcctID(asset_id, (int)accountList.get(0));
	        if(assetAcctID <= 0) {
	        	String htmlMessage = "<html>"
            	        + "<div style='font-family: Arial, sans-serif; padding: 5px;'>"
            	        + "<span style='color: #D97706; font-size: 14px; font-weight: bold;'>⚠ Missing Account Asset Accoutn ID</span>"
            	        + "<br/><br/>"
            	        + "<span style='color: #374151;'>The Asset Account ID is not found for Asset:</span>"
            	        + "<br/>"
            	        + "<span style='color: #DC2626; font-weight: bold;'>" + asset_id + "</span>"
            	        + "<br/>"
            	        + "<span style='color: #6B7280; font-size: 11px;'>(Row " + (rowIndex + 1) + ")</span>"
            	        + "</div>"
            	        + "</html>";
            	FDialog.warn(m_WindowNo, form, "", htmlMessage);
            	return;
	        }
	        //System.out.println("  Asset: " + assetId + " - " + assetName);

	        if (m_transferOrgListboxList != null && m_transferOrgListboxList.size() > rowIndex) {
	            Listbox transferOrgListbox = m_transferOrgListboxList.get(rowIndex);
	            ListItem selectedOrg = transferOrgListbox.getSelectedItem();
	            
//	            if (selectedOrg == null) {
//	                FDialog.warn(m_WindowNo, form, "Missing Organization", 
//	                            "Please select Transfer Organization for Asset:\n" + assetName + 
//	                            "\n(Row " + (rowIndex + 1) + ")");
//	                return;
//	            }	            	            
	  
	            if(selectedOrg == null) {
	            	String htmlMessage = "<html>"
	            	        + "<div style='font-family: Arial, sans-serif; padding: 5px;'>"
	            	        + "<span style='color: #D97706; font-size: 14px; font-weight: bold;'>⚠ Missing Transfer Organization</span>"
	            	        + "<br/><br/>"
	            	        + "<span style='color: #374151;'>Please select Transfer Organization for Asset:</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #DC2626; font-weight: bold;'>" + asset_id + "</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #6B7280; font-size: 11px;'>(Row " + (rowIndex + 1) + ")</span>"
	            	        + "</div>"
	            	        + "</html>";
	            	FDialog.warn(m_WindowNo, form, "", htmlMessage);
	            	return;
	            }
	            
	            
	            
	            
	            KeyNamePair orgKnp = (KeyNamePair) selectedOrg.getValue();
	            if (orgKnp.getKey() == 0) {
//	                FDialog.warn(m_WindowNo, form, "Missing Organization", 
//	                            "Please select Transfer Organization for Asset:\n" + assetName + 
//	                            "\n(Row " + (rowIndex + 1) + ")");
	            	
	            	String htmlMessage = "<html>"
	            	        + "<div style='font-family: Arial, sans-serif; padding: 5px;'>"
	            	        + "<span style='color: #D97706; font-size: 14px; font-weight: bold;'>⚠ Missing Transfer Organization</span>"
	            	        + "<br/><br/>"
	            	        + "<span style='color: #374151;'>Please select Transfer Organization for Asset:</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #DC2626; font-weight: bold;'>" + asset_id + "</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #6B7280; font-size: 11px;'>(Row " + (rowIndex + 1) + ")</span>"
	            	        + "</div>"
	            	        + "</html>";
	            	FDialog.warn(m_WindowNo, form,"", htmlMessage);
	                return;
	            }	            
	            //System.out.println("  Transfer Organization: " + orgKnp.getName());
	        }

//	        if (m_transferPersonListboxList != null && m_transferPersonListboxList.size() > rowIndex) {
//	            Listbox transferPersonListbox = m_transferPersonListboxList.get(rowIndex);
//	            ListItem selectedPerson = transferPersonListbox.getSelectedItem();
//	            
//	            if (selectedPerson == null) {
//	                FDialog.warn(m_WindowNo, form, "Missing Transfer Person", 
//	                            "Please select Transfer Person for Asset:\n" + assetName + 
//	                            "\n(Row " + (rowIndex + 1) + ")");
//	                return;
//	            }
//	            
//	            KeyNamePair personKnp = (KeyNamePair) selectedPerson.getValue();
//	            if (personKnp.getKey() == 0 || personKnp.getName().isEmpty() || 
//	                personKnp.getName().equals("Select Person")) {
//	                FDialog.warn(m_WindowNo, form, "Missing Transfer Person", 
//	                            "Please select Transfer Person for Asset:\n" + assetName + 
//	                            "\n(Row " + (rowIndex + 1) + ")");
//	                return;
//	            }
//	            
//	            System.out.println("  Transfer Person: " + personKnp.getName());
//	        }

//	        if (m_transferCostCenterListboxList != null && m_transferCostCenterListboxList.size() > rowIndex) {
//	            Listbox costCenterListbox = m_transferCostCenterListboxList.get(rowIndex);
//	            ListItem selectedCostCenter = costCenterListbox.getSelectedItem();
//	            
//	            if (selectedCostCenter == null) {
//	                FDialog.warn(m_WindowNo, form, "Missing Cost Center", 
//	                            "Please select Transfer Cost Center for Asset:\n" + assetName + 
//	                            "\n(Row " + (rowIndex + 1) + ")");
//	                return;
//	            }
//	            
//	            KeyNamePair costCenterKnp = (KeyNamePair) selectedCostCenter.getValue();
//	            if (costCenterKnp.getKey() == 0 || costCenterKnp.getName().isEmpty() ||
//	                costCenterKnp.getName().equals("Select Costcenter")) {
//	                FDialog.warn(m_WindowNo, form, "Missing Cost Center", 
//	                            "Please select Transfer Cost Center for Asset:\n" + assetName + 
//	                            "\n(Row " + (rowIndex + 1) + ")");
//	                return;
//	            }
//	            
//	            System.out.println("  Transfer Cost Center: " + costCenterKnp.getName());
//	        }

	        if (m_transferDateEditorList != null && m_transferDateEditorList.size() > rowIndex) {
	            WDateEditor transferDateEditor = m_transferDateEditorList.get(rowIndex);
	            Timestamp transferDate = (Timestamp) transferDateEditor.getValue();
	            
	            if (transferDate == null) {
//	                FDialog.warn(m_WindowNo, form, "Missing Transfer Date", 
//	                            "Please select Transfer Date for Asset:\n" + assetName + 
//	                            "\n(Row " + (rowIndex + 1) + ")");
	                
	                String htmlMessage = "<html>"
	            	        + "<div style='font-family: Arial, sans-serif; padding: 5px;'>"
	            	        + "<span style='color: #D97706; font-size: 14px; font-weight: bold;'>⚠ Missing Transfer Date</span>"
	            	        + "<br/><br/>"
	            	        + "<span style='color: #374151;'>Please select Transfer Date for Asset:</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #DC2626; font-weight: bold;'>" + asset_id + "</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #6B7280; font-size: 11px;'>(Row " + (rowIndex + 1) + ")</span>"
	            	        + "</div>"
	            	        + "</html>";
	            	FDialog.warn(m_WindowNo, form,"", htmlMessage);
	                return;
	            }	            
//	            System.out.println("  Transfer Date: " + transferDate);
	            
	            Calendar cal = Calendar.getInstance();
                cal.setTime(transferDate);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                transferDate = new Timestamp(cal.getTimeInMillis());

                int daySelected = cal.get(Calendar.DAY_OF_MONTH);
                int lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
                if (daySelected == lastDay) {

                    //FDialog.error(0, "Error", "Selection of the last day of the month is not allowed.");
                    String htmlMessage = "<html>"
	            	        + "<div style='font-family: Arial, sans-serif; padding: 5px;'>"
	            	        + "<span style='color: #D97706; font-size: 14px; font-weight: bold;'>⚠ Last day of Month</span>"
	            	        + "<br/><br/>"
	            	        + "<span style='color: #374151;'>Selection of the last day of the month is not allowed  for Asset:</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #DC2626; font-weight: bold;'>" + asset_id + "</span>"
	            	        + "<br/>"
	            	        + "<span style='color: #6B7280; font-size: 11px;'>(Row " + (rowIndex + 1) + ")</span>"
	            	        + "</div>"
	            	        + "</html>";
	            	FDialog.warn(m_WindowNo, form,"", htmlMessage);
                    return;
                }
                
                Listbox transferOrgListbox = m_transferOrgListboxList.get(rowIndex);
	            ListItem selectedOrg = transferOrgListbox.getSelectedItem();
	            KeyNamePair orgKnp = (KeyNamePair) selectedOrg.getValue();
	            int toOrgId = orgKnp.getKey();
	            
                MPeriod period = MPeriod.get(Env.getCtx(), transferDate, toOrgId);

                if (period == null) {
                	FDialog.info(m_WindowNo, form, "No period found for the selected transfer date.");
                    break;
                }

                int periodId = period.getC_Period_ID();
                
                String isPeriodOpen = isPeriodOpen(transferDate);
        		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
        			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
        			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
        			return;
        		}
 //               System.out.println("Period ID:(check) " + periodId);
	        }
	    }
	    
//	    System.out.println("=== All Validations Passed ===");
	    
	    showTransferConfirmationDialog(selectedIndices);
	}// check()

	/**
	 * Show Transfer Confirmation Dialog
	 */
	private void showTransferConfirmationDialog(final ArrayList<Integer> selectedIndices) {
	    // Create dialog window
	    final org.adempiere.webui.component.Window dialog = new org.adempiere.webui.component.Window();
	    dialog.setTitle("Confirm Asset Transfer - " + selectedIndices.size() + " Asset(s) Selected");
	    dialog.setClosable(true);
	    dialog.setBorder("normal");
	    dialog.setWidth("90%");
	    dialog.setHeight("70%");
	    dialog.setPosition("center");
	    dialog.setSizable(true);
	    
	    // Create main panel
	    Panel mainPanel = new Panel();
	    mainPanel.setStyle("padding: 10px");
	    
	    // Create grid to display selected assets
	    Grid selectedAssetsGrid = new Grid();
	    selectedAssetsGrid.setStyle("width: 100%; border: 1px solid #FFFFFF;"); // #ccc
	    Rows rows = selectedAssetsGrid.newRows();
	    
	    // Create header row
	    Row headerRow = rows.newRow();
	    headerRow.setStyle("background-color: #4A90E2; font-weight: bold;"); //#e0f0ff
//	    headerRow.setStyle(
//	    	    "background-color: #2C3E50;" +   // dark blue-gray
//	    	    "color: white;" +               // white text
//	    	    "font-weight: bold;" +
//	    	    "text-align: center;" +
//	    	    "height: 35px;"
//	    	);
//	    headerRow.setStyle(
//	    	    "background-color: #34495E;" + 
//	    	    "color: #ECF0F1;" +
//	    	    "font-weight: bold;" +
//	    	    "text-align: center;" +
//	    	    "height: 35px;"
//	    	);
	    
	    
	    


	    Label t = new Label("No");
	    t.setStyle("color:#FFFFFF; font-weight:bold; text-align:center");
	    headerRow.appendCellChild(t);
	    
	    t = new Label("Organization");
	    t.setStyle("color:#FFFFFF; font-weight:bold; text-align:center");
	    headerRow.appendCellChild(t);
	    
	    t = new Label("Asset ID");
	    t.setStyle("color:#FFFFFF; font-weight:bold; text-align:center");
	    headerRow.appendCellChild(t);
	    
	    t = new Label("Transfer Organization");
	    t.setStyle("color:#FFFFFF; font-weight:bold; text-align:center");
	    headerRow.appendCellChild(t);
	    
	    t = new Label("Transfer Person");
	    t.setStyle("color:#FFFFFF; font-weight:bold; text-align:center");
	    headerRow.appendCellChild(t);
	    
	    t = new Label("Transfer Costcenter");
	    t.setStyle("color:#FFFFFF; font-weight:bold; text-align:center");
	    headerRow.appendCellChild(t);
	    
	    t = new Label("Transfer Date");
	    t.setStyle("color:#FFFFFF; font-weight: bold; text-align:center");
	    headerRow.appendCellChild(t);
	    
//	    headerRow.appendChild(new Label("No"));
//	    headerRow.appendChild(new Label("Organization"));
//	    headerRow.appendChild(new Label("Asset ID"));
//	    headerRow.appendChild(new Label("Transfer Organization"));
//	    headerRow.appendChild(new Label("Transfer Person"));
//	    headerRow.appendChild(new Label("Transfer Costcenter"));
//	    headerRow.appendChild(new Label("Transfer Date"));
	    
	    // Add data rows
	    for (int i = 0; i < selectedIndices.size(); i++) {
	        int index = selectedIndices.get(i);
	        Vector line = (Vector) m_assetTransferLineList.get(index);
	        
	        int org_id = (Integer) line.get(0);
	        String org_name = "";
	        if(org_id > 0) {        	
	        	Object[] Object = getIDandNameByID("AD_Org", "Name", org_id);
	        	org_name = (String) Object[1];
	        }
	        
	        String inventoryNo = (String) line.get(1);
	        
	        // Get selected organization
	        Listbox organizationListbox = m_transferOrgListboxList.get(index);
	        ListItem selectedOrg = organizationListbox.getSelectedItem();
	        String selectedOrgName = "";
	        
	        if (selectedOrg != null) {
	            KeyNamePair knp = (KeyNamePair) selectedOrg.getValue();
	            selectedOrgName = knp.getName();

	        }
	        
	        // Get selected transfer person
	        Listbox transferPersonListbox = m_transferPersonListboxList.get(index);
	        ListItem selectedPerson = transferPersonListbox.getSelectedItem();
	        String transferPersonName = "";
	        int transferPersonId = 0;
	        
	        if (selectedPerson != null) {
	            KeyNamePair knp = (KeyNamePair) selectedPerson.getValue();
	            transferPersonName = knp.getName();
	            transferPersonId = knp.getKey();
	        }
	        
	        // Get selected transfer costcenter
	        Listbox transferCostCenterListbox = m_transferCostCenterListboxList.get(index);
	        ListItem selectedTransferCostCenter = transferCostCenterListbox.getSelectedItem();
	        String transferCostCenter = "";
	        int transferCostCenterId = 0;
	        
	        if (selectedTransferCostCenter != null) {
	            KeyNamePair knp = (KeyNamePair) selectedTransferCostCenter.getValue();
	            transferCostCenter = knp.getName();
	            transferCostCenterId = knp.getKey();
	        }
	        
	        // Get transfer date
	        WDateEditor transferDateEditor = m_transferDateEditorList.get(index);
	        Timestamp transferDate = (Timestamp) transferDateEditor.getValue();
	        String transferDateStr = transferDate != null ? transferDate.toString().substring(0, 10) : "";
	        
	        
	        Row dataRow = rows.newRow();
	        if (i % 2 == 0) {
	            dataRow.setStyle("background-color: #f9f9f9;");//#f9f9f9
	        }
	        
	        Label r = new Label(String.valueOf(i + 1));
	        r.setStyle("text-align:center");
	        dataRow.appendCellChild(r);
	        
	        r = new Label(org_name != null ? org_name : "");
	        r.setStyle("text-align:center");
	        dataRow.appendCellChild(r);
	        
	        r = new Label(String.valueOf(inventoryNo));
	        r.setStyle("text-align:center");
	        dataRow.appendCellChild(r);
	        
	        r = new Label(selectedOrgName);
	        r.setStyle("text-align:center");
	        dataRow.appendCellChild(r);
	        
	        r = new Label(transferPersonName);
	        r.setStyle("text-align:center");
	        dataRow.appendCellChild(r);
	        
	        r = new Label(transferCostCenter);
	        r.setStyle("text-align:center");
	        dataRow.appendCellChild(r);
	        
	        r = new Label(transferDateStr);
	        r.setStyle("text-align:center");
	        dataRow.appendCellChild(r);
	        
//	        dataRow.appendChild(new Label(String.valueOf(i + 1)));
//	        dataRow.appendChild(new Label(org != null ? org : ""));
//	        dataRow.appendChild(new Label(String.valueOf(assetId)));
//	        dataRow.appendChild(new Label(selectedOrgName));
//	        dataRow.appendChild(new Label(transferPersonName));
//	        dataRow.appendChild(new Label(transferCostCenter));
//	        dataRow.appendChild(new Label(transferDateStr));
	        
	    }
	    
	    mainPanel.appendChild(selectedAssetsGrid);
	    
	    // Create button panel
	    Panel buttonPanel = new Panel();
	    buttonPanel.setStyle("text-align: center; padding: 10px; margin-top: 10px;");
	    
	    Button proceedBtn = new Button("Proceed");
	    proceedBtn.setStyle("margin-right: 10px; background-color: #4CAF50; color: Green; font-weight: bold; padding: 8px 20px;");//4CAF50
	    proceedBtn.addEventListener(Events.ON_CLICK, new EventListener() {
	        @Override
	        public void onEvent(Event event) throws Exception {
	            dialog.onClose();
	            processAssetTransfer(selectedIndices);
	            System.out.println("Data is Ok");
	        }
	    });
	    
	    Button cancelBtn = new Button("Cancel");
	    cancelBtn.setStyle("background-color: #f44336; color: red; font-weight: bold; padding: 8px 20px;");
	    cancelBtn.addEventListener(Events.ON_CLICK, new EventListener() {
	        @Override
	        public void onEvent(Event event) throws Exception {
	            dialog.onClose();
	            log.info("Asset transfer cancelled by user");
	        }
	    });
	    
	    buttonPanel.appendChild(proceedBtn);
	    buttonPanel.appendChild(cancelBtn);
	    
	    // Add panels to dialog
	    VerticalBox vbox = new VerticalBox();
	    vbox.setWidth("100%");
	    vbox.setHeight("100%");
	    vbox.appendChild(mainPanel);
	    vbox.appendChild(buttonPanel);
	    
	    dialog.appendChild(vbox);
	    dialog.setParent(form);
	    dialog.doModal();
	}
	/**
	 * Process Asset Transfer - Save to t_asset_transfer_history
	 */
	private void processAssetTransfer(ArrayList<Integer> selectedIndices) {
	   
	    boolean isCommit = true;
	    trx = null;
	    int successCount = 0;
	    int failCount = 0;
	    String info = "";
	    
	    try {	       
	        //String trxName = Trx.createTrxName("AssetTransfer");
	        //trx = Trx.get(trxName, true);
	        trx = Trx.get(Trx.createTrxName("AssetTransfer"), true);
	      	trx.start();
	        	        
	        if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());	      		
			}
	      	else 
	      	{ // Transaction is not active
	      		info = info + "<font color=red>Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Asset Transfer History Not Save");
			}
	        
	        int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
	        int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
	        int ad_org_id = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
	        	        
	        String savedDocNo = "";
	        
	        if (trx.isActive()) {
	        	MAssetTransferEXT transfer = null;
	        	for (int i = 0; i < selectedIndices.size(); i++) {
		            try {
		                int index = selectedIndices.get(i);
		                Vector line = (Vector) m_assetTransferLineList.get(index);		           
		                
		                // Get asset data from vector
		                int org_id = (Integer) line.get(0);
		                String inventoryNo = (String) line.get(1);
		                int asset_id = (Integer) line.get(2);
		                int group_id = (Integer) line.get(3);
		                int category_id = (Integer) line.get(4);		                
		                
		                // Get selected transfer organization
		                Listbox transferOrgListbox = m_transferOrgListboxList.get(index);
		                ListItem selectedOrg = transferOrgListbox.getSelectedItem();
		                
		                int toOrgId = 0;
		                String toOrgName = "";
		                
		                if (selectedOrg != null) {
		                    KeyNamePair orgKnp = (KeyNamePair) selectedOrg.getValue();
		                    toOrgId = orgKnp.getKey();
		                    toOrgName = orgKnp.getName();
		                }	                
		                
		                // Get selected transfer person
		                Listbox transferPersonListbox = m_transferPersonListboxList.get(index);
		                ListItem selectedPerson = transferPersonListbox.getSelectedItem();
		                
		                int toPersonId = 0;
		                String toPersonName = "";
		                
		                if (selectedPerson != null) {
		                    KeyNamePair personKnp = (KeyNamePair) selectedPerson.getValue();
		                    toPersonId = personKnp.getKey();
		                    toPersonName = personKnp.getName();
		                }
		                		                
		                // Get selected transfer person
		                Listbox transferCostcenterListbox = m_transferCostCenterListboxList.get(index);
		                ListItem selectedCostcenter = transferCostcenterListbox.getSelectedItem();
		                
		                String toCostcenterName = "";
		                int toCostcenterId = 0;
		                if (selectedCostcenter != null) {
		                    KeyNamePair costcenterKnp = (KeyNamePair) selectedCostcenter.getValue();
		                    toCostcenterId = costcenterKnp.getKey();
		                    toCostcenterName = costcenterKnp.getName();
		                }
		                		                
		                // Get transfer date
		                WDateEditor transferDateEditor = m_transferDateEditorList.get(index);
		                Timestamp transferDate = (Timestamp) transferDateEditor.getValue();
		                
		                if (transferDate == null) {
		                    transferDate = new Timestamp(System.currentTimeMillis());
		                }
		                Calendar cal = Calendar.getInstance();
		                cal.setTime(transferDate);
		                cal.set(Calendar.HOUR_OF_DAY, 0);
		                cal.set(Calendar.MINUTE, 0);
		                cal.set(Calendar.SECOND, 0);
		                cal.set(Calendar.MILLISECOND, 0);
		                transferDate = new Timestamp(cal.getTimeInMillis());
		                // 2. Check if it is the Last Day of the Month
		                int daySelected = cal.get(Calendar.DAY_OF_MONTH);
		                int lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);	
		                
		                //MPeriod period = MPeriod.get(Env.getCtx(), transferDate, m_WindowNo);
		                MPeriod period = MPeriod.get(Env.getCtx(), transferDate, toOrgId);

//		                if (period == null) {
//		                	FDialog.info(m_WindowNo, form, "No period found for the selected transfer date.");
//		                    break;
//		                }

		                int periodId = period.getC_Period_ID();
		                // Get asset organization ID
//		                int assetOrgId = getAssetOrgId(assetId, trxName);
		               // int assetOrgId = AD_Org_ID;
		                
//		                if (assetOrgId <= 0) {
//		                    System.out.println("ERROR: Could not find organization for asset");
//		                    failCount++;
//		                    info = "Could not Find Organization for Asset: " + inventoryNo;
//		                    isCommit = false;
//		                    break;
//		                }
		                if(toOrgId != org_id && isCommit == true) {
		                	transfer = new MAssetTransferEXT(Env.getCtx(), 0, get_TrxName());
		                	int a_asset_acct = 0;
		                	int A_Accumdepreciation_Acct = 0;
		                	int A_Depreciation_Acct = 0;
		                	int A_Disposal_Revenue_Acct = 0;
		                	int A_Disposal_Loss_Acct = 0;
		                	Vector accountList = getAllAccountByAssetID(asset_id);
		                	
		                	a_asset_acct = (Integer) accountList.get(0);
	        	        	A_Accumdepreciation_Acct = (Integer) accountList.get(1);
	        	        	A_Depreciation_Acct = (Integer) accountList.get(2);
	        	        	A_Disposal_Revenue_Acct = (Integer) accountList.get(3);
	        	        	A_Disposal_Loss_Acct = (Integer) accountList.get(4);		        	        
		        	        
		        	        String A_Asset_Acct_Str = getStringByID(a_asset_acct);
		        	        String A_Accumdepreciation_Acct_Str = getStringByID(a_asset_acct);
		        	        String A_Depreciation_Acct_Str = getStringByID(a_asset_acct);
		        	        
		                	int C_AcctSchema_ID = getAcctSchemaID();
		                	int A_Asset_Acct_ID = getAssetAcctID(asset_id, a_asset_acct);
		                			                	
		                	transfer.setAD_Org_ID(toOrgId);
		                	transfer.setDateAcct(transferDate);
		                	transfer.setDateDoc(transferDate);
		                	transfer.setC_Period_ID(periodId);
		                	transfer.setA_Asset_ID(asset_id);
		                	transfer.setPostingType("A");
		                	
		                	transfer.setA_Asset_Acct_ID(A_Asset_Acct_ID);
		                	
		                	transfer.setA_Asset_Acct(a_asset_acct);
//		                	transfer.setA_Accumdepreciation_Acct(A_Accumdepreciation_Acct);
//		                	transfer.setA_Depreciation_Acct(A_Depreciation_Acct);
//		                	transfer.setA_Disposal_Revenue_Acct(A_Disposal_Revenue_Acct);
//		                	transfer.setA_Disposal_Loss_Acct(A_Disposal_Loss_Acct);
//		                	transfer.setDocAction(transfer.DOCACTION_Complete);
		                	
//		                	transfer.setA_Asset_New_Acct(a_asset_acct);
//		                	transfer.setA_Accumdepreciation_New_Acct(A_Accumdepreciation_Acct);
//		                	transfer.setA_Depreciation_New_Acct(A_Depreciation_Acct);
//		                	transfer.setA_Disposal_Revenue_New_Acct(A_Disposal_Revenue_Acct);
//		                	transfer.setA_Disposal_Loss_New_Acct(A_Disposal_Loss_Acct);
		                	
		                	MAssetAcct acct = MAssetAcct.forA_Asset_ID(Env.getCtx(),C_AcctSchema_ID,
		                			asset_id, "A", transferDate, get_TrxName());
		                	transfer.setA_Asset_Acct(acct.getA_Asset_Acct());
		                	transfer.setA_Asset_New_Acct(acct.getA_Asset_Acct());
		                	
		                	//Accumulated Depreciation Account
		                	transfer.setA_Accumdepreciation_Acct(acct.getA_Accumdepreciation_Acct());
		                	transfer.setA_Accumdepreciation_New_Acct(acct.getA_Accumdepreciation_Acct());
		                	
		                	//Depreciation Account
		                	transfer.setA_Depreciation_Acct(acct.getA_Depreciation_Acct());
		                	transfer.setA_Depreciation_New_Acct(acct.getA_Depreciation_Acct());
		                	
		                	//Disposal revenue
		                	transfer.setA_Disposal_Revenue_Acct(acct.getA_Disposal_Revenue_Acct());
		                	transfer.setA_Disposal_Revenue_New_Acct(acct.getA_Disposal_Revenue_Acct());
		                	
		                	//Disposal Loss Account
		                	transfer.setA_Disposal_Loss_Acct(acct.getA_Disposal_Loss_Acct());
		                	transfer.setA_Disposal_Loss_New_Acct(acct.getA_Disposal_Loss_Acct());
		                	
		                	transfer.setA_Asset_Acct_Str(A_Asset_Acct_Str);
		                	transfer.setA_Accumdepreciation_Acct_Str(A_Accumdepreciation_Acct_Str);
		                	transfer.setA_Depreciation_Acct_Str(A_Depreciation_Acct_Str);
		                	
		                	transfer.setA_Transfer_Balance_IS(false);
		                	transfer.setC_AcctSchema_ID(C_AcctSchema_ID);
		                			                	
		                	isCommit = transfer.save();
		                	// Inside your loop, after a successful save/process:
			   		         if (isCommit) {
			   		             savedDocNo = transfer.getDocumentNo(); // Capture it while the object is active
			   		         }
		    				if(!isCommit)
		    				{
		    					String msg = ""+CLogger.retrieveError().getName();
								info=info+"<br><font color=red> @ERROR@ <br>Asset Transfer Not Save: "+msg+"</font>"+"\n";
		    					System.out.println("Transger not save.................");
		    					isCommit = false;
//		    		      		info = info + "\n<font color=red size=3>Error : Asset Transfer Not Save.\n"+"" +
//		    							"The reason May be:" + Msg.translate(Env.getCtx(), transfer.getProcessMsg());
		    				}	                	
		                }
		                		                
		    	        if(isCommit == true) {
		    	        	int historyId = getNextTransferHistoryId(get_TrxName());
			    	        
			    	        X_T_Asset_Transfer_History history = new X_T_Asset_Transfer_History(
			    	            Env.getCtx(), 
			    	            0,
			    	            get_TrxName()
			    	        );
			    	        
			    	        //history.setAD_Client_ID(AD_Client_ID);

			    	        history.set_ValueNoCheck("T_Asset_Transfer_History_ID", historyId);
			    	        
			    	        history.setAD_Org_ID(ad_org_id);
			    	        history.setInventoryNo(inventoryNo);
			    	        history.setA_Asset_ID(asset_id);
			    	        history.setTransfer_Org_ID(toOrgId);
			    	        history.setTransfer_Person(toPersonName);
			    	        history.setHR_Employee_ID(toPersonId);
			    	        history.setTransfer_Costcenter(toCostcenterName);
			    	        history.setC_Activity_ID(toCostcenterId);
			    	        history.setTransfer_Date(transferDate);
			    	        
			    	        boolean saved = history.save();
			    	        
			                if (saved) {
			                    successCount++;
			                } else {
			                    failCount++;
			                    isCommit = false;
			                    info = "Failed to save Transfer for Asset " + inventoryNo;		                  
			                }
		    	        }		                
		            } catch (Exception ex) {
		                failCount++;
		                isCommit = false;
		                info = "Error: " + ex.getMessage();
		                System.out.println("ERROR: " + ex.getMessage());
		                ex.printStackTrace();
		            }		            
		       
		        }// for loop
	        	
	        	if(isCommit){
					
					transfer.setDocAction(transfer.DOCACTION_Complete);
					boolean isProcessed = false;
					isProcessed = transfer.processIt(transfer.DOCACTION_Complete);
					
					if(!isProcessed)
					{
						isCommit = false;
			      		info = info + "\n<font color=red size=3>Error : Asset Transfer Not Completed.\n" + "" +
								"The reason May be:" + Msg.translate(Env.getCtx(), transfer.getProcessMsg());
					}
				}
	        	
	        	if (isCommit) {
		            trx.commit();
		            System.out.println("\n✓ All transfers saved successfully!");		          
		            FDialog.info(m_WindowNo, form, "Success", successCount + " transfer(s) saved successfully!");		            
		            handleSearch();
		            
		        } else {
		            trx.rollback();
		            System.out.println("\n✗ Transaction rolled back");
		            System.out.println("Success: " + successCount + ", Failed: " + failCount);		            
		            FDialog.error(m_WindowNo, form, "Transfer Failed", "Failed: " + failCount + " transfer(s)\n" + info);
		        }
	        }else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}	        	        
	        
	    } catch (Exception e) {
	        if (trx != null) {
	            trx.rollback();
	        }
	        System.out.println("FATAL ERROR: " + e.getMessage());
	        e.printStackTrace();
	        FDialog.error(m_WindowNo, form, "Error", "Transfer failed: " + e.getMessage());
	    } finally {
	        if (trx != null) {
	            trx.close();
	            trx = null;
	            set_TrxName(null);
	        }
	    }
	}// processAssetTransfer
	
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx
		
	/**
	 * Handle Search Button Click
	 */
	private void handleSearch() {

//		Object orgValue = orgField.getValue();
//		if (orgValue != null) {
//		    orgFieldValue = Integer.valueOf(orgValue.toString());
//		}
//	    
//		String value = assetNoField.getValue();
//		assetNo = (value != null && !value.isEmpty()) ? Integer.parseInt(value) : 0;
//		
//		if(orgFieldValue > 0) {
//			clearAssetLines();
//			if(assetNo > 0) {				
//				getAssetTransferLineData(orgFieldValue, assetNo);
//			} else {
//				getAssetTransferLineData(orgFieldValue);
//			}
//		}
		getAssetTransferLineData();
		if (assetTransferLineRows != null) {
	        assetTransferLineRows.getChildren().clear();
	    }
		showAssetLines();

	    
	} // handleSearch
	
	/**
	 * Clear all asset lines and lists
	 */
	private void clearAssetLines() {
	    // Clear data lists
	    m_assetTransferLineList.clear();
	    m_assetSelectList.clear();
	    m_transferOrgListboxList.clear();
	    m_transferPersonListboxList.clear();
	    m_transferCostCenterListboxList.clear();
	    m_transferDateEditorList.clear();
	    m_requisitionListboxList.clear();
	    
	    grpAssetTransfer.getChildren().clear();
	    
	    assetTransferLineCount = 0;	    
	} //clearAssetLines
	
	private void getAssetTransferLineData() {
 
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		System.out.println("getAssetTransferLineData and client_id:" + AD_Client_ID);
		StringBuffer b_sql = new StringBuffer();
		b_sql.append("SELECT ")
		     .append("(SELECT ad.ad_org_id FROM ad_org ad WHERE ad.ad_org_id = asset.ad_org_id) AS org_id, ")
		     .append("asset.inventoryno AS inventoryno, ")
		     .append("asset.a_asset_id AS asset_id, ")
		     .append("(SELECT ag.a_asset_group_id FROM a_asset_group ag WHERE ag.a_asset_group_id = asset.a_asset_group_id) AS asset_group_id, ")
		     .append("pc.m_product_category_id AS product_category_id, ")
		     .append("ath.transfer_date AS transfer_date, ")
		     .append("ath.hr_employee_id AS hr_employee_id, ")
		     .append("ath.c_activity_id AS c_activity_id, ")
		     .append("asset.m_product_id AS product_id ")
		     .append("FROM a_asset asset ")
		     .append("LEFT JOIN m_product pp ON pp.m_product_id = asset.m_product_id ")
		     .append("LEFT JOIN m_product_category pc ON pc.m_product_category_id = pp.m_product_category_id ")
		     .append("LEFT JOIN ( ")
		     .append("    SELECT a_asset_id, transfer_date, hr_employee_id, c_activity_id, transfer_person, transfer_costcenter ")
		     .append("    FROM ( ")
		     .append("        SELECT ath.*, ")
		     .append("               ROW_NUMBER() OVER (PARTITION BY a_asset_id ORDER BY transfer_date DESC) AS rn ")
		     .append("        FROM t_asset_transfer_history ath ")
		     .append("    ) sub ")
		     .append("    WHERE rn = 1 ")
		     .append(") ath ON asset.a_asset_id = ath.a_asset_id ")
		    // .append("WHERE asset.processed = 'Y'");
		     .append("WHERE asset.processed = 'Y' AND asset.ad_client_id = ").append(AD_Client_ID)
			 .append(" and 1=1");


		if (AD_Org_ID > 0)
		    b_sql.append(" AND asset.ad_org_id = ").append(AD_Org_ID);
//		else
//			b_sql.append(" AND asset.ad_org_id = null");
		
		if (C_Activity_ID > 0)
		    b_sql.append(" AND ath.c_activity_id = ").append(C_Activity_ID);
//		else
//			b_sql.append(" AND ath.c_activity_id = null");

		if (M_ProductCategory_ID > 0)
		    b_sql.append(" AND pc.m_product_category_id = ").append(M_ProductCategory_ID);
//		else
//			b_sql.append(" AND pc.m_product_category_id = null");

		if (A_Asset_Group_ID > 0)
		    b_sql.append(" AND asset.a_asset_group_id = ").append(A_Asset_Group_ID);
//		else
//			b_sql.append(" AND asset.a_asset_group_id = null");

		if (HR_Employee_ID > 0)
		    b_sql.append(" AND ath.hr_employee_id = ").append(HR_Employee_ID);
//		else
//			b_sql.append(" AND ath.hr_employee_id = null");
		
				
		b_sql.append(" ORDER BY asset.name");
		
		m_assetTransferLineList.clear();
		ArrayList newAssetData = new ArrayList();
	
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try {
			
			pstmt = DB.prepareStatement(b_sql.toString());
			rs = pstmt.executeQuery();
			
			while (rs.next()) {
	            Vector line = new Vector();
	            
	            // Store each name field from the query result
	            line.add(rs.getInt("org_id"));
	            line.add(rs.getString("inventoryno"));
	            line.add(rs.getInt("asset_id"));                  
	            line.add(rs.getInt("asset_group_id"));            
	            line.add(rs.getInt("product_category_id"));      
	            line.add(rs.getString("transfer_date"));      
	            line.add(rs.getInt("HR_Employee_ID")); // assign person
	            line.add(rs.getInt("c_activity_id")); // cost center
	            line.add(rs.getInt("product_id"));
	            
	            newAssetData.add(line);
	        }
			m_assetTransferLineList.addAll(newAssetData);
			
			log.info("Loaded " + m_assetTransferLineList.size() + " assets for organization " + AD_Org_ID);
			
		} catch (SQLException ex) {
			log.log(Level.SEVERE, b_sql.toString(), ex);
			FDialog.error(m_WindowNo, form, "Error loading assets: " + ex.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
	} // Get line data	
	
	/**
	 * Show Asset Lines - Similar to findShipment in WInventoryAdjustment
	 */
	private void showAssetLines() {
		if(m_assetTransferLineList.size() > 8) {
			assetLineHeaderWidth = 98.8;
		} else {
			assetLineHeaderWidth = 100;
		}		
		createAssetTransferLinePanel();
		assetTransferLineCount = 0;
	    	    
		for (int i = 0; i < m_assetTransferLineList.size(); i++) {
			Vector line = (Vector) m_assetTransferLineList.get(i);
			displayAssetLine(line, i);
		}		
	}
	
	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		Object source = e.getSource();
		if (source == orgField) {
			AD_Org_ID = 0;
			
			Object orgValue = orgField.getValue();
			if (orgValue != null) {
				AD_Org_ID = Integer.valueOf(orgValue.toString());
			}
			
			APersonField.removeAllItems();
			APersonField.setValue(null);
			KeyNamePair[] assinPersonFieldKeyNamePair = getAPerson();
			for (int i = 0; i < assinPersonFieldKeyNamePair.length; i++) {
				APersonField.appendItem(assinPersonFieldKeyNamePair[i].getName(), assinPersonFieldKeyNamePair[i]);
			}		    		    		    		    
		}
	} // vetoableChange


//	BigDecimal totPrice = Env.ZERO;

	public int getStatusID() {
		return statusID;
	}

	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	public int getOrgID() {
		return orgID;
	}

	public void setOrgID(int org_id) {
		orgID = org_id;
	}
	
	/**
	 * Get Array of getAPerson
	 * 
	 * @return AssinPerson
	 */
//	private KeyNamePair[] getAPerson2() {
//		
//		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
//		System.out.println("ad_client_id:" + AD_Client_ID + " ad_org_id:" + AD_Org_ID);
//		String sql = "" + "SELECT HR_Employee_id, name  FROM  HR_Employee  " + "WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID // and
//				+ " and AD_Org_ID =" + AD_Org_ID
//				+ " ORDER BY Name";
////		System.out.println("sql"+sql);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "HR_Employee", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//	}
	private KeyNamePair[] getAPerson() {
	    int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
	    
	    String sql = "SELECT he.HR_Employee_ID, cb.Name " +
	                 "FROM HR_Employee he " +
	                 "JOIN C_BPartner cb ON (he.C_BPartner_ID = cb.C_BPartner_ID) " +
	                 "WHERE he.AD_Org_ID = ? AND he.AD_Client_ID = ? AND he.IsActive = 'Y' " +
	                 "ORDER BY cb.Name";
	    String finalSql = MRole.getDefault().addAccessSQL(sql, "he", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO);

	    return DB.getKeyNamePairs(finalSql, true, AD_Org_ID, AD_Client_ID);
	}
	
	/**
	 * Get Array of getGroup
	 * 
	 * @return Group
	 */
	private KeyNamePair[] getGroup() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT a_asset_group_id,name  FROM  a_asset_group  " + "WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID // and
																									// AD_Org_ID="+orgId
				+ " ORDER BY Name";
//		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "a_asset_group", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//		
	}
	
	/**
	 * Get Array of getCategory
	 * 
	 * @return Category
	 */
	private KeyNamePair[] getCategory() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT m_product_category_id,name  FROM  m_product_category  " + "WHERE  isActive='Y' and ad_client_id = " + AD_Client_ID // and
																									// AD_Org_ID="+orgId
				+ " ORDER BY Name";
//		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "m_product_category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//		
	}
	/**
	 * Get Array of getCostCenter
	 * 
	 * @return CostCenter
	 */
	private KeyNamePair[] getCostCenter() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT c_activity_id,name  FROM  c_activity  " + "WHERE  isActive='Y' and ad_client_id = " + AD_Client_ID // and
																									// AD_Org_ID="+orgId
				+ " ORDER BY Name";
//		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "c_activity", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//		
	}
	/**
	 * Get Array of getTransferPerson
	 * 
	 * @return TransferPerson
	 */
	private KeyNamePair[] getTransferPerson(int ad_org_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select he.HR_Employee_id, cb.name from hr_employee he "
				+ " join c_bpartner cb on (he.c_bpartner_ID=cb.c_bpartner_ID)"
				+ " where he.ad_client_ID=" + AD_Client_ID 
				+ " and he.isActive='Y'"
				+ " and he.ad_org_id =" + ad_org_id
				+ " ORDER BY cb.Name";
//		String sql = "" + "SELECT HR_Employee_id,name  FROM  HR_Employee  " + "WHERE  isActive='Y' and ad_client_id = " + AD_Client_ID // and
//																									// AD_Org_ID="+orgId
//				+ " ORDER BY Name";

		return DB.getKeyNamePairs(sql, true);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "HR_Employee", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//		
	}
	private KeyNamePair[] getRequisition(int ad_org_id, int product_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "SELECT  \n"
				+ "    reqline.m_requisitionline_id,\n"
				+ "    req.documentno || '-' || reqline.line || '-' || prod.name AS description\n"
				+ " FROM a_asset AS asset\n"
				+ " LEFT JOIN m_requisitionline AS reqline \n"
				+ "    ON reqline.m_product_id = asset.m_product_id \n"
				+ " LEFT JOIN m_requisition AS req \n"
				+ "    ON req.m_requisition_id = reqline.m_requisition_id \n"
				+ " LEFT JOIN m_product AS prod \n"
				+ "    ON prod.m_product_id = asset.m_product_id \n"
				+ " WHERE req.docstatus = 'CO'\n"
				+ "  AND asset.m_product_id = " + product_id
				+ "  AND asset.ad_org_id = " + ad_org_id + " "
				+ " GROUP BY \n"
				+ "    reqline.m_requisitionline_id,\n"
				+ "    req.documentno,\n"
				+ "    reqline.line,\n"
				+ "    prod.name " ;
		return DB.getKeyNamePairs(sql, true);
	
	}
	
	private String getAssignPersonName(int HR_Employee_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String name = "";
		String sql = " select he.HR_Employee_id, cb.name from hr_employee he "
				+ " join c_bpartner cb on (he.c_bpartner_ID=cb.c_bpartner_ID)"
				+ " where he.ad_client_ID=?" 
				+ " and he.isActive='Y'"
				+ " and he.HR_Employee_id =?";
				//+ " ORDER BY cb.Name";

		PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	    	pstmt = DB.prepareStatement(sql, null);
	    	pstmt.setInt(1, AD_Client_ID);
			pstmt.setInt(2, HR_Employee_id);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				name = rs.getString(2);
			}
			rs.close();
			pstmt.close();
	    }catch(Exception e) {
	    	log.log(Level.SEVERE, sql, e);
			
	    }
		return name;		
	}
	
	/**
	 * Get Array of getTransferCostCenter
	 * 
	 * @return TransferCostCenter
	 */
	private KeyNamePair[] getTransferCostCenter() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT c_activity_id,name  FROM  c_activity  " + "WHERE  isActive='Y' and AD_Client_ID = " + AD_Client_ID // and
																									// AD_Org_ID="+orgId
				+ " ORDER BY Name";
//		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "c_activity", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//		
	}
	/**
	 * Get Next ID - Simple reliable method
	 */
	private int getNextTransferHistoryId(String trxName) {
	    String sql = "SELECT COALESCE(MAX(t_asset_transfer_history_id), 999999) + 1 " +
	                 "FROM t_asset_transfer_history";
	    
	    int nextId = DB.getSQLValue(trxName, sql);	    	    
	    return nextId;
	}
	
	private String isPeriodOpen(Timestamp DateTrx) // throws Exception
	{
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}
	private Vector getAllAccountByAssetID(int asset_id) {
		Vector account = new Vector();
		
		String sql = "SELECT \n"	
				+ "    A_Asset_Acct,"
				+ "    A_Accumdepreciation_Acct,\n"
				+ "    A_Depreciation_Acct,\n"
				+ "    A_Disposal_Revenue_Acct,\n"
				+ "    A_Disposal_Loss_Acct"				
				+ " FROM A_Asset_Acct\n"
				+ " WHERE A_Asset_ID = ?"
				+ " ORDER BY ValidFrom DESC\n"
				+ " LIMIT 1; ;";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, asset_id);
			rs = pstmt.executeQuery();
			while (rs.next()) {

				account.add(rs.getInt("A_Asset_Acct"));            //0				
				account.add(rs.getInt("A_Accumdepreciation_Acct"));//1
				account.add(rs.getInt("A_Depreciation_Acct"));     //2
				account.add(rs.getInt("A_Disposal_Revenue_Acct")); //3
				account.add(rs.getInt("A_Disposal_Loss_Acct"));    //4            	         
	        }					
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return account;
	}
	private int getAcctSchemaID() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int schemaID = 0;
		
		String sql = " select C_AcctSchema_ID from C_AcctSchema where ad_client_id = ?"
				+ " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, AD_Client_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				schemaID = rs.getInt("C_AcctSchema_ID");           	         
	        }					
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return schemaID;
	}//getAcctSchemaID
	private int getAssetAcctID(int asset_id, int asset_acct) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int assetAcctID = 0;
		
		String sql = " select a_asset_acct_id from a_asset_acct where ad_client_id = ? and a_asset_acct = ? and a_asset_id= ? ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, AD_Client_ID);
			pstmt.setInt(2, asset_acct);
			pstmt.setInt(3, asset_id);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				assetAcctID = rs.getInt("a_asset_acct_id");           	         
	        }					
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return assetAcctID;
	}//getAcctSchemaID
	private String getStringByID(int ID) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String str = "";
		String name = "";
	    String sql = " SELECT C_ValidCombination.combination AS DefaultValue FROM C_ValidCombination "
	    		+ " WHERE C_ValidCombination.C_ValidCombination_ID = ?";
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	    	pstmt = DB.prepareStatement(sql, null);
	    	pstmt.setInt(1, ID);	
			rs = pstmt.executeQuery();
			if (rs.next()) {
				str = rs.getString(1);
			}
			rs.close();
			pstmt.close();
	    }catch(Exception e) {
	    	log.log(Level.SEVERE, sql, e);
			
	    }
	    return str;
	}

}

