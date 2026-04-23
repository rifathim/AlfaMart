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
 * @work- This form is for creating summary requisition .               *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-06-2018								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;
import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MAttributeValue;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MRole;
import org.sysnova.model.X_M_ProductionBatch;
import org.sysnova.model.X_M_ProductionBatchLine;
import org.sysnova.model.X_T_RequisitionLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;



public class WProductionIssueReceive extends CustomViewFormFactory implements IFormController, EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
		return form;
	}
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WRequisitionForm.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	Row LeaveColRow=null;
	private Groupbox grpSelectProd = new Groupbox();
	Panel ReqListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	private ArrayList m_selectionList = new ArrayList();
	ArrayList lineListData = new ArrayList(); 
	
	////
	private String m_trxName = null;
	private Listbox MFGProductField = new Listbox();
	private Listbox MFGNoField = new Listbox();
	private WDateEditor dateField = new WDateEditor();
	Checkbox isfinalReceiveField = new Checkbox();
	private Textbox mfgOrderQtyField = new Textbox();
	private Textbox mfgReceivedQtyField = new Textbox();
	private WNumberEditor mfgProductionQtyField =new WNumberEditor("mfgProductionQtyField", false, false, true, DisplayType.Quantity, "");
	int m_M_Product_ID = 0;
	BigDecimal productionqty=Env.ZERO;
	X_M_ProductionBatchLine productionbatchline=null;
	ArrayList actualQtyList=new ArrayList();
	
	int M_ProductionBatch_ID =0;
	////
	
	private String info="";
	Trx trx = null;

	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");
	private int AD_Org_ID=0;
	int record_ID=0;
	//===================
	int plan_loc_ID=0;
	int planline_ID =0;
	int AD_User_ID=0;
	private Label locationLabel = new Label("Location");
	private Listbox locationField =  new Listbox();
	int location_ID=0;
	private Label wareHouseLabel = new Label("Warehouse");
	private Listbox wareHouseField = new Listbox();
	private ArrayList moveLineLabelList = new ArrayList();
	int ad_warehouseFrom_id=0;
	HashMap ll =new HashMap();
	
	Label activityLabel1=new Label("Segment");
	private Listbox activityField1 = new Listbox();
	int Segment_ID=0;
	
	private Label functionLabel = new Label("Function");
	private Listbox functionField =  new Listbox();
	int function_ID=0;
	
	int c_doctype_ID=0;
	//==================
	private WDateEditor mfgdateField = new WDateEditor();
	private WDateEditor expdateField = new WDateEditor();
	
	private Label MFGperiodLabel = new Label("MFG Period"); 
	private Listbox MFGperiodField=new Listbox();
	int MFG_Period_ID=0;
				
	private Label ExpiryperiodLabel = new Label("Expiry Period"); 
	private Listbox ExpiryperiodField=new Listbox();
	int  Expiry_Period_ID=0;
	
	private Label costAllocPLabel = new Label("Cost Allocation(%)");
	private Label costAllocPField = new Label("");


	///////////////////

	public WProductionIssueReceive()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel ();
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}

	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		
		c_doctype_ID = getDocType_ID("Production");

	}
	
	private void createMainPanel ()
	{
		grpSelectionPanel.setStyle("height:25%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;");
		form.appendChild(grpSelectionPanel);
	
		Caption caption = new Caption("Issue Products");
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(true);
		grpSelectProd.setStyle("height:65%;overflow:auto;top:25%;position:absolute;width:100%");
		form.appendChild(grpSelectProd);
		
		confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("Production Issue Receive");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();		
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(),2);
		ZKUpdateUtil.setWidth(orgField.getComponent(),"100%");
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		//locatorField
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setName("selectionWarehouse");
	//	wareHouseField.setWidth("98%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);	
			
			if(wareHouseKeyNamePair[i].getKey() > 0 && loginWarHouse == wareHouseKeyNamePair[i].getKey() ) {
				wareHouseField.setSelectedIndex(i);	
				ad_warehouseFrom_id= loginWarHouse;
			}
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		wareHouseLabel.setStyle("font-weight:bold");
		row1.appendCellChild(wareHouseField,2);
	//	wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		
		Label MFGNoLabel = new Label("MFG Plan No");
		MFGNoLabel.setStyle("font-weight: bold");
		KeyNamePair[] keyNamePair = getMFGOrders();
		MFGNoField.setRows(1);
		MFGNoField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++) {
			MFGNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(MFGNoLabel.rightAlign(), 1);
		row1.appendCellChild(MFGNoField, 3);
	//	MFGNoField.setStyle("width:170px");
		ZKUpdateUtil.setWidth(MFGNoField,"100%");
		MFGNoField.addEventListener(Events.ON_SELECT, this);
				
		Label MFGProductLabel = new Label("Product");
		MFGProductLabel.setStyle("font-weight:bold");
		KeyNamePair[] keyProductNamePair = getMFGOrdersProduct(M_ProductionBatch_ID);
		MFGProductField.setRows(1);
		MFGProductField.setMold("select");
		for (int i = 0; i < keyProductNamePair.length; i++) {
			MFGProductField.appendItem(keyProductNamePair[i].getName(), keyProductNamePair[i]);
		}
		row1.appendCellChild(MFGProductLabel, 1);
		row1.appendCellChild(MFGProductField, 2);
		//MFGProductField.setStyle("width:250px");
		ZKUpdateUtil.setWidth(MFGProductField,"100%");
		MFGProductField.addEventListener(Events.ON_SELECT, this);
								
		Label finalReceiveLabel = new Label("Final Receive");
		finalReceiveLabel.setStyle("font-weight: bold");
		row1.appendCellChild(finalReceiveLabel.rightAlign(),1);
		row1.appendCellChild(isfinalReceiveField, 1);
		isfinalReceiveField.setStyle("font-weight: bold");
		isfinalReceiveField.addActionListener(this);
		
		
		row1 = rows.newRow();
		
		Label orderQtyLabel = new Label("MFG Plan Qty");
		orderQtyLabel.setStyle("font-weight: bold");
		row1.appendCellChild(orderQtyLabel, 1);
		row1.appendCellChild(mfgOrderQtyField, 2);
		//mfgOrderQtyField.setStyle("width:250px");
		ZKUpdateUtil.setWidth(mfgOrderQtyField,"100%");
		mfgOrderQtyField.addEventListener(Events.ON_CHANGE, this);
		mfgOrderQtyField.setReadonly(true);

		Label receivedQtyLabel = new Label("Produced Qty");
		receivedQtyLabel.setStyle("font-weight: bold");
		row1.appendCellChild(receivedQtyLabel,1);
		row1.appendCellChild(mfgReceivedQtyField,2);
		//mfgReceivedQtyField.setStyle("width:170px");
		ZKUpdateUtil.setWidth(mfgReceivedQtyField,"100%");
		mfgReceivedQtyField.addEventListener(Events.ON_CHANGE, this);
		mfgReceivedQtyField.setReadonly(true);
		
		Label productionQtyLabel = new Label("Production Qty");
		productionQtyLabel.setStyle("font-weight: bold");
		row1.appendCellChild(productionQtyLabel,1);
		row1.appendCellChild(mfgProductionQtyField.getComponent(), 2);
		ZKUpdateUtil.setWidth(mfgProductionQtyField.getComponent(),"60%");
		mfgProductionQtyField.addValueChangeListener(this);
		
		//private Label costAllocPLabel = new Label("Cost Allocation(%)");
		row1.appendCellChild(costAllocPLabel);
		row1.appendCellChild(costAllocPField);
		
		Label dateLabel = new Label("Date");
		dateLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(), 5);
		dateField.addValueChangeListener(this);
		
		row1 = rows.newRow();
		
		Label t = new Label("MFG Date");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);
		//row1.appendCellChild(mfgdateField.getComponent(),2);
		MFGperiodField.setRows(1);
		MFGperiodField.setMold("select");
		MFGperiodField.setName("type");
		KeyNamePair[]  warehouseKeyNamePair = getPeriod(0);
		MFGperiodField.setRows(1);
		MFGperiodField.setMold("select");
		ZKUpdateUtil.setWidth(MFGperiodField, "100%");
		for (int i = 0; i < warehouseKeyNamePair.length; i++)
		{
			MFGperiodField.appendItem(warehouseKeyNamePair[i].getName(), warehouseKeyNamePair[i]);
		}
		MFGperiodField.setEnabled(false);
		MFGperiodField.addActionListener(this);
		row1.appendCellChild(MFGperiodField, 2);
		mfgdateField.setReadWrite(false);	
				
		t = new Label("Expiry Date");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);
		//row1.appendCellChild(expdateField.getComponent(),2);
		
		ExpiryperiodField.setRows(1);
		ExpiryperiodField.setMold("select");
		ExpiryperiodField.setName("type");
		warehouseKeyNamePair = getPeriod(0);
		ExpiryperiodField.setRows(1);
		ExpiryperiodField.setMold("select");
		ZKUpdateUtil.setWidth(ExpiryperiodField, "100%");
		for (int i = 0; i < warehouseKeyNamePair.length; i++)
		{
			ExpiryperiodField.appendItem(warehouseKeyNamePair[i].getName(), warehouseKeyNamePair[i]);
		}
		ExpiryperiodField.setEnabled(false);
		ExpiryperiodField.addActionListener(this);
		row1.appendCellChild(ExpiryperiodField,2);
		
		expdateField.setReadWrite(false);	
					
		row1.appendCellChild(locationLabel,1);
		locationLabel.setStyle("font-weight:bold");
		locationField.setRows(1);
		locationField.setMold("select");
		locationField.setName("type");
		KeyNamePair[] locationKeyNamePair = getLocation();
		locationField.setRows(1);
		locationField.setMold("select");
		//locationField.setWidth("98%");
		ZKUpdateUtil.setWidth(locationField, "100%");
		for (int i = 0; i < locationKeyNamePair.length; i++)
		{
			locationField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
		}
		locationField.setEnabled(true);
		locationField.addActionListener(this);
		row1.appendCellChild(locationField,2);
				
		
		row1.appendCellChild(activityLabel1,1);
		activityLabel1.setStyle("font-weight:bold"); 
		activityField1.setRows(1);
		activityField1.setMold("select"); 
		activityField1.setName("type"); 
		KeyNamePair[] aListKeyNamePair = getActivity(); 
		//activityField.setWidth("150px");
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
		//functionField.setWidth("200px");
		ZKUpdateUtil.setWidth(functionField, "100%");
		for (int i = 0; i < functionKeyNamePair.length; i++)
		{
			functionField.appendItem(functionKeyNamePair[i].getName(), functionKeyNamePair[i]);
		}
		functionField.setEnabled(true);
		functionField.addActionListener(this);
		row1.appendCellChild(functionField,2);
	
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		if(((String)name).equals("mfgProductionQtyField"))
		{
			productionqty=(BigDecimal)mfgProductionQtyField.getValue();
			addReqList();
			getLineData();
			for(int i= 0; i<lineListData.size();i++) {
				ArrayList ln=(ArrayList)lineListData.get(i);
				display_Line(ln, i+1);
			}
		}
	}

	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		//////
		if(source == MFGProductField) {
			planline_ID =0;
			m_M_Product_ID = 0;
			mfgOrderQtyField.setValue("");
			mfgReceivedQtyField.setValue("");
			//MFGNoField.removeAllItems();
			ListItem listitemProduct = MFGProductField.getSelectedItem();
			KeyNamePair productFieldKeyNamePair = null;
			Object productFieldvalue = null;
			if (listitemProduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemProduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				planline_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
			
			if(planline_ID > 0) {
				
				X_M_ProductionBatchLine bline = new X_M_ProductionBatchLine(Env.getCtx(),planline_ID, null);
				m_M_Product_ID = bline.getM_Product_ID();
				
				mfgOrderQtyField.setValue(""+bline.getQtyOrdered());
				mfgReceivedQtyField.setValue(""+bline.getProductionQty());
				
				//mfgdateField.setValue(bline.getmfgDate());
				//expdateField.setValue(bline.getexpirydate());
				
				MFGperiodField.setValue(bline.getMFG_Period().getName());
				MFG_Period_ID= bline.getMFG_Period_ID();
				ExpiryperiodField.setValue(bline.getExpiry_Period().getName());
				Expiry_Period_ID= bline.getExpiry_Period_ID();
			}
			
			addReqList();
			getLineData();
			for(int i= 0; i<lineListData.size();i++) {
				ArrayList ln=(ArrayList)lineListData.get(i);
				display_Line(ln, i+1);
			}
			
		}
		else if(source == MFGNoField) {
			M_ProductionBatch_ID=0;
			mfgOrderQtyField.setValue("");
			mfgReceivedQtyField.setValue("");
			plan_loc_ID=0;
			ListItem listitem = MFGNoField.getSelectedItem();
			KeyNamePair accountFieldKeyNamePair = null;
			Object accountFieldvalue = null;
			if (listitem != null) {
				accountFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				accountFieldvalue = accountFieldKeyNamePair.getKey();
				M_ProductionBatch_ID = Integer.valueOf(accountFieldvalue + "").intValue();
				/*
				 * productionbatchline = new X_M_ProductionBatchLine(Env.getCtx(),
				 * M_ProductionBatch_ID, null);
				 * mfgOrderQtyField.setValue(""+productionbatchline.getQtyOrdered());
				 * mfgReceivedQtyField.setValue(""+productionbatchline.getProductionQty());
				 */
				X_M_ProductionBatch productionbatch  = new X_M_ProductionBatch(Env.getCtx(), M_ProductionBatch_ID, null);
				plan_loc_ID =productionbatch.getM_Locator_ID();
			}
			
			addReqList();
			
			MFGProductField.removeAllItems();
			KeyNamePair[] keyProductNamePair = getMFGOrdersProduct(M_ProductionBatch_ID);
			for (int i = 0; i < keyProductNamePair.length; i++) {
				MFGProductField.appendItem(keyProductNamePair[i].getName(), keyProductNamePair[i]);
			}
		}
		else if (source == functionField)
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
			Segment_ID  = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				Segment_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}			
		}
		else if (source instanceof Label)
		{
			
			//===============
			if(mfgProductionQtyField.getValue() == null){
				FDialog.error(m_WindowNo, form, "Error", "Please Enter Production Qty.");
				return;
			}			
			//=============
			
			for (int i = 0; i < lineListData.size(); i++)
			{
				ArrayList ln=(ArrayList)lineListData.get(i);
				int bom_ID = (Integer) ln.get(0);
				Label ordrLabel=(Label)moveLineLabelList.get(i);
				WNumberEditor movQty=(WNumberEditor)actualQtyList.get(i);	
				BigDecimal actualqty=(BigDecimal)(movQty.getValue());
				
				BigDecimal prod_cost_percent = (BigDecimal) ln.get(5);
				BigDecimal bom_cost_percent = (BigDecimal) ln.get(6);
				String componenetType=(String) ln.get(7);

				
				if (source == ordrLabel && componenetType.contains("CO"))
				{
					if(!isSelectionSelected(m_selectionList.get(i))){
			        	FDialog.error(m_WindowNo, form, "FillMandatory", " Line Not Selected ");
						return;
					}
					if(bom_ID > 0){
						ArrayList lineMap=new ArrayList();
						if(ll.containsKey(bom_ID))
							lineMap=(ArrayList)ll.get(bom_ID);	
						
						int loc=i;
						WMoveLineAttrListLoc ss=new WMoveLineAttrListLoc(m_WindowNo,bom_ID,
								lineMap,ad_warehouseFrom_id, plan_loc_ID,M_ProductionBatch_ID,actualqty);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

							@Override
							public void onEvent(Event event) throws Exception {
								
								if(ss.getList() != null && ss.getList().size() > 0)
									ll.put(bom_ID,ss.getList());
							
								System.out.println(ll);
								
								if(ll.containsKey(bom_ID)) {
									ArrayList lineMap1=(ArrayList)ll.get(bom_ID);	
									BigDecimal totalqty =Env.ZERO;
									for(int j=0;j<lineMap1.size();j++){
			      						Vector line1=(Vector)lineMap1.get(j);
							        	int C_OrderLine_ID = (Integer)line1.get(0);
							        	BigDecimal qty = (BigDecimal)line1.get(1);
							        	totalqty=totalqty.add(qty);
									}
									movQty.setValue(totalqty);
									actualQtyList.set(loc, movQty);
									ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: #229954");

								}
								else
								{
									movQty.setValue(actualqty);
									actualQtyList.set(loc, movQty);
									ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: #229954");
								}
							}
						});
					}
					
				}				
			}			
		}
		///////
		
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}		
	}
	

	public void  addReqList()
	{
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}
		if(ReqListPanel !=null)
		{
			ReqListPanel.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}	
		actualQtyList.clear();
		moveLineLabelList.clear();
		ll.clear();
		
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("SL No.");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("UOM");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Product Category");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
				
		t=new Label("Qty Per UOM");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("BOM Qty");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Available Qty");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
						
		t=new Label("Actual Qty");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Cost Allocation (%)");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(ReqListPanel);
		ReqListPanel.setStyle("height:98%; width:100%; overflow:auto");
		ReqListPanel.appendChild(productLayout);
		ReqListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);
	}
	
	
	private void display_Line(ArrayList line, int ln)
	{
		DecimalFormat df = new DecimalFormat("#,###.00");
		productRow = productRows.newRow();  
		if(ln%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
	   int bom_ID = (Integer) line.get(0);
	   String name=(String) line.get(1);
	   BigDecimal perUnitQty = (BigDecimal) line.get(2);
	   BigDecimal stdQty = (BigDecimal) line.get(3);
	   BigDecimal actualQty = (BigDecimal) line.get(4);
	   
	   BigDecimal prod_cost_percent = (BigDecimal) line.get(5);
	   BigDecimal bom_cost_percent = (BigDecimal) line.get(6);
	   String componenetType=(String) line.get(7);

	   costAllocPField.setValue(""+prod_cost_percent);
	   
	   /*if(stdQty != null && stdQty.compareTo(Env.ZERO) <= 0) {
		   stdQty=Env.ZERO;
	   }*/
	    
	   
	   	Checkbox cb = new Checkbox();
		cb.setEnabled(false);
		cb.addActionListener(this);		
		cb.setSelected(true);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		productRow.appendCellChild(new Label(""+ln),1);	
		
		MProduct product =new MProduct (Env.getCtx(),bom_ID,null);

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,2);
		label.addEventListener(Events.ON_CLICK, this);
		label.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
        moveLineLabelList.add(label);
        
		productRow.appendCellChild(new Label(name),2);		
		productRow.appendCellChild(new Label(product.getC_UOM().getName()),1);		
		productRow.appendCellChild(new Label(product.getM_Product_Category().getName()),2);		
		productRow.appendCellChild(new Label(""+perUnitQty).rightAlign(),1);
		productRow.appendCellChild(new Label(""+stdQty).rightAlign(),1);
		
		BigDecimal avalQty = getAvlQty(bom_ID, plan_loc_ID);
		productRow.appendCellChild(new Label(""+avalQty.setScale(2,BigDecimal.ROUND_FLOOR)).rightAlign(),1);
		
		WNumberEditor actualqty = new WNumberEditor("actualqty", false, false, true, DisplayType.Quantity, "");
		actualqty.setValue(stdQty);
		actualqty.setReadWrite(true);
		productRow.appendCellChild(actualqty.getComponent(),1);
		actualQtyList.add(actualqty);
		
		productRow.appendCellChild(new Label(""+bom_cost_percent.setScale(2,BigDecimal.ROUND_FLOOR)).rightAlign(),1);

		
	}

	private void isCheck()
	{
		if(dateField.getValue() == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Date.");
			return;
		}
		else if(mfgProductionQtyField.getValue() == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Enter Production Qty.");
			return;
		}
		else if(mfgOrderQtyField.getValue() == ""){
			FDialog.error(m_WindowNo, form, "Error", "Please Select MFG No.");
			return;
		}		
		else if(mfgReceivedQtyField.getValue()!="" && mfgOrderQtyField.getValue()!="")
		{
			String ReceivedQty= mfgReceivedQtyField.getValue();
			String OrderQty= mfgOrderQtyField.getValue();
			BigDecimal receivedQty = new BigDecimal(ReceivedQty);
			BigDecimal orderQty = new BigDecimal(OrderQty);
			
			BigDecimal useqty=receivedQty.add(productionqty);
			
			if(useqty.compareTo(orderQty)==1)
			{
				FDialog.error(m_WindowNo, form, "Error", "Production Qty is Greater than Ordered Qty.");
				return;
			}
		}
		
		if(plan_loc_ID <=0) {
			FDialog.error(m_WindowNo, form, "Error", "Locator Not found");
			return;
		}	
		
		if(function_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Please Select Function.");
			return;
		}
		if(location_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Please Select Location.");
			return;
		}
		
		if(Segment_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Please Select Segment.");
			return;
		}
		
		if(c_doctype_ID <=0) {
			FDialog.error(m_WindowNo, form, "Error", "Document Type - 'Production' not found.");
			return;
		}
		
		for (int i = 0; i < m_selectionList.size() ; i++) 
  		{
			if (!isSelectionSelected(m_selectionList.get(i))) {
				continue;
			}	
			ArrayList ln =(ArrayList) lineListData.get(i);
			int bom_Product_ID = (Integer) ln.get(0);
			
			BigDecimal prod_cost_percent = (BigDecimal) ln.get(5);
			BigDecimal bom_cost_percent = (BigDecimal) ln.get(6);
			String componenetType=(String) ln.get(7);
			
			MProduct bprod = new MProduct(Env.getCtx(),bom_Product_ID,null);

			if(componenetType.equals("CO")) {
				BigDecimal avalQty = getAvlQty(bom_Product_ID, plan_loc_ID);
				if(avalQty.compareTo(Env.ZERO) <= 0 ) {
					FDialog.error(m_WindowNo, form, "Error", "Available Qty Not found for "+bprod.getValue()+"_"
							+bprod.getName());
					return;
				}
				if(avalQty.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Available Qty Not found for "+bprod.getValue()+"_"
							+bprod.getName());
					return;
				}
				WNumberEditor actualqtyEditor=(WNumberEditor)actualQtyList.get(i);	
				BigDecimal actualqty=(BigDecimal)(actualqtyEditor.getValue());
				
				if(actualqty.compareTo(avalQty) == 1) {
					FDialog.error(m_WindowNo, form, "Error", "Actual Qty can not be greater than"
							+ " Avilable Qty for "+bprod.getValue()+"_" +bprod.getName());
					return;
					
				}
				BigDecimal qtyentered = Env.ZERO;
				
				if (ll.containsKey(bom_Product_ID)){

						ArrayList list1=(ArrayList)ll.get(bom_Product_ID);
						for(int j=0;j<list1.size();j++){
							Vector line1=(Vector)list1.get(j);
			        	int attribute_ID = (Integer)line1.get(0);
			        	BigDecimal qty = (BigDecimal)line1.get(1);
			        	BigDecimal avlQty = (BigDecimal)line1.get(2);
			    		MAttributeSetInstance ats=new MAttributeSetInstance(Env.getCtx(),attribute_ID,null);
			    		int m_locatorfrom_id = (Integer)line1.get(3);

			        	if(qty.compareTo(Env.ZERO) == 0)
			        		continue;
			        	
			        	qtyentered=qtyentered.add(qty);

						BigDecimal availableQty=getAvlQtyWithAttrib(bom_Product_ID, m_locatorfrom_id,attribute_ID);
						if(availableQty.compareTo(qty) < 0){
		    				FDialog.error(m_WindowNo, form, "FillMandatory", "Qty not available for Product :"+bprod.getName());
		    				confirmPanel.setEnabled("Ok", true);
		    				return;
						}											
	  				}	
				}
	  			else{
					FDialog.error(m_WindowNo, form, "FillMandatory", "No qty selected for Product : "+bprod.getName());
					confirmPanel.setEnabled("Ok", true);
					return;
	  			}
				
				if(actualqty.compareTo(qtyentered) != 0) {
					FDialog.error(m_WindowNo, form, "Error", "Actual Qty mismatched with"
							+ " selected Qty for "+bprod.getValue()+"_" +bprod.getName());
					return;
					
				}
			}

  		}
				
		if(lineListData != null && lineListData.size() > 0){
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		try {
			FDialog.ask(m_WindowNo, form,"Want To Save","", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							cmd_save();
						}
						else{
						}
				}
			});
		} 
		catch (Exception e) {
		}
	}

	private void cmd_save() {
		Boolean IsCommit = true;
		info="";
		record_ID=0;
		String reqNo="";
		BigDecimal prod_cost_percent = Env.ZERO;
		if(costAllocPField.getValue() != null && !costAllocPField.getValue().equals("")) {
			prod_cost_percent = new BigDecimal(costAllocPField.getValue().toString());
		}
		
		try
		{
			trx = Trx.get(Trx.createTrxName("WProductionIssueReceive"), true);
			System.out.println("WRequisitionAssignmentForm.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
				set_TrxName(trx.getTrxName());

				MProduction p= null;
				int Line=0;
				
				int produced_attr_ID=0;
				
	      		if(m_selectionList != null && m_selectionList.size() > 0 && IsCommit){
	      			
	      			MProduct prod = new MProduct(Env.getCtx(),m_M_Product_ID,null);
					
					p=new MProduction(Env.getCtx(), 0, get_TrxName());
					p.setAD_Org_ID(AD_Org_ID);
					p.setName(prod.getName());
					p.setMovementDate((Timestamp)dateField.getValue());
					p.setM_Product_ID(m_M_Product_ID);
					p.setM_Locator_ID(plan_loc_ID);
					p.setProductionQty(productionqty);
					p.setIsCreated("Y");
					p.setIsUseProductionPlan(false);
					p.setDocAction(p.DOCACTION_Complete);
					p.setUser2_ID(location_ID);
					p.setC_DocType_ID(c_doctype_ID);
					
					//p.setM_ProductionBatch_ID(M_ProductionBatch_ID);
					//p.setM_ProductionBatchLine_ID(planline_ID);
					
					p.set_ValueOfColumn("M_ProductionBatch_ID", M_ProductionBatch_ID);
					p.set_ValueOfColumn("M_ProductionBatchLine_ID", planline_ID);
					
					if(!p.save()) {
						IsCommit = false;
					}
					
					if(IsCommit) {
						MProductionLine pl=new MProductionLine(Env.getCtx(), 0, get_TrxName());
						pl.setAD_Org_ID(AD_Org_ID);
						pl.setM_Production_ID(p.get_ID());
						pl.setM_Product_ID(m_M_Product_ID);
						pl.setM_Locator_ID(plan_loc_ID);
						pl.setPlannedQty(productionqty);
						pl.setMovementQty(productionqty);
						pl.set_ValueOfColumn("CostAllocationPerc", prod_cost_percent);
						pl.setLine(Line);

						//pl.setC_Activity_ID(Segment_ID);
  						//pl.setUser1_ID(function_ID);
  						
  						pl.set_ValueOfColumn("C_Activity_ID", Segment_ID);
  						pl.set_ValueOfColumn("User1_ID", function_ID);
  						
  						//==========
  						if(prod.getM_AttributeSet_ID() > 0) {

  							produced_attr_ID = getproduced_attr_ID(M_ProductionBatch_ID,  get_TrxName());
  							if(produced_attr_ID <=0) {
  								IsCommit = false;
  							}
  							pl.setM_AttributeSetInstance_ID(produced_attr_ID);
  						}
  						//===============
  						
						if(!pl.save()) {
							IsCommit = false;
						}
						else {
							Line=Line+10;
						}
					}
	      			
	      		for (int i = 0; i < m_selectionList.size() && IsCommit; i++) 
	      		{
					if (!isSelectionSelected(m_selectionList.get(i))) {
						continue;
					}	
					ArrayList ln =(ArrayList) lineListData.get(i);
					int bom_Product_ID = (Integer) ln.get(0);
					String bomprodname = (String) ln.get(1);
					BigDecimal peruniqty = (BigDecimal) ln.get(2);
					BigDecimal stdqty = (BigDecimal) ln.get(3);
					
					//BigDecimal prod_cost_percent = (BigDecimal) ln.get(5);
					BigDecimal bom_cost_percent = (BigDecimal) ln.get(6);
					
					WNumberEditor actualqtyEditor=(WNumberEditor)actualQtyList.get(i);	
					BigDecimal actualqty=(BigDecimal)(actualqtyEditor.getValue());
					MProduct bprod = new MProduct(Env.getCtx(),bom_Product_ID,null);
					
					if (ll.containsKey(bom_Product_ID) && IsCommit){

						ArrayList list1=(ArrayList)ll.get(bom_Product_ID);
						for(int j=0;j<list1.size();j++){
							Vector line1=(Vector)list1.get(j);
				        	int attribute_ID = (Integer)line1.get(0);
				        	BigDecimal qty = (BigDecimal)line1.get(1);
				        	BigDecimal avlQty = (BigDecimal)line1.get(2);
				    		MAttributeSetInstance ats=new MAttributeSetInstance(Env.getCtx(),attribute_ID,null);
				    		int m_locatorfrom_id = (Integer)line1.get(3);
	
				        	if(qty.compareTo(Env.ZERO) == 0)
				        		continue;
				        	
				        	if(m_locatorfrom_id != plan_loc_ID)
				        		IsCommit = false;
			        	
				        	MProductionLine pl1=new MProductionLine(Env.getCtx(), 0, get_TrxName());
							pl1.setAD_Org_ID(AD_Org_ID);
							pl1.setM_Production_ID(p.get_ID());
							pl1.setM_Product_ID(bom_Product_ID);
							pl1.setM_Locator_ID(plan_loc_ID);
							pl1.setPlannedQty(qty);
							pl1.setMovementQty(qty.negate());
							pl1.setQtyUsed(qty);
							pl1.setM_AttributeSetInstance_ID(attribute_ID);
							pl1.set_ValueOfColumn("CostAllocationPerc", bom_cost_percent);
							pl1.setLine(Line);

							//pl1.setC_Activity_ID(Segment_ID);
	  						//pl1.setUser1_ID(function_ID);
	  						
	  						pl1.set_ValueOfColumn("C_Activity_ID", Segment_ID);
	  						pl1.set_ValueOfColumn("User1_ID", function_ID);

	  						
							if(!pl1.save()) {
								IsCommit = false;
								
							}
							else {
								Line=Line+10;
							}
						}		
					}
					else {
						MProductionLine prodLine = new MProductionLine (Env.getCtx(),0,trx.getTrxName()); 
		    			prodLine.setM_Production_ID(p.getM_Production_ID());
						prodLine.setM_Product_ID(bom_Product_ID);
						prodLine.setM_Locator_ID(plan_loc_ID);
						prodLine.setMovementQty(actualqty);
						prodLine.setQtyUsed(actualqty);
						prodLine.setProcessed(false);
						prodLine.setLine(Line);
						prodLine.setAD_Org_ID(AD_Org_ID);						
						prodLine.set_ValueOfColumn("CostAllocationPerc", bom_cost_percent);
  						
						prodLine.set_ValueOfColumn("C_Activity_ID", Segment_ID);
						prodLine.set_ValueOfColumn("User1_ID", function_ID);

						if(!prodLine.save())
						{
							IsCommit=false;
	    					//info="Could not save production plan line for Product : "+pmp.getValue()+"-"+pmp.getName();
						}
						else {
							Line=Line+10;
						}
					}
					/*
					MProductionLine pl1=new MProductionLine(Env.getCtx(), 0, get_TrxName());
					pl1.setAD_Org_ID(AD_Org_ID);
					pl1.setM_Production_ID(p.get_ID());
					pl1.setM_Product_ID(bom_Product_ID);
					pl1.setM_Locator_ID(plan_loc_ID);
					pl1.setPlannedQty(actualqty);
					pl1.setMovementQty(actualqty.negate());
					pl1.setQtyUsed(actualqty);
					if(!pl1.save()) {
						IsCommit = false;
					}
					*/
  	      		}
	      		
	      		if(planline_ID > 0 && IsCommit) {
					
					X_M_ProductionBatchLine bline = new X_M_ProductionBatchLine(Env.getCtx(),planline_ID, get_TrxName());
					bline.setProductionQty(bline.getProductionQty().add(productionqty));
					
					if(isfinalReceiveField.isSelected()) {
						bline.setIsComplete(true);
					}
										
					if(!bline.save()) {
						IsCommit = false;
					}else {
						
						X_M_ProductionBatch productionbatch  = new X_M_ProductionBatch(Env.getCtx(), M_ProductionBatch_ID, get_TrxName());
						if(productionbatch.getM_Product_ID() == bline.getM_Product_ID()) {
							productionbatch.setQtyCompleted(productionbatch.getQtyCompleted().add(productionqty));
						}
						if(!productionbatch.save()) {
							IsCommit = false;
						}

					}
				}
	      		
	      		if(IsCommit ) {
	      								
					boolean isProcessed = p.processIt(p.DOCACTION_Complete);
					if (isProcessed && IsCommit != false) {
						boolean isInvSave = p.save();
						if (!isInvSave) {
							IsCommit = false;
							info = info + "\n<font color=red size=3>Error : Production  Not Saved.\n"+p.getProcessMsg();
						}
					} else {
						IsCommit = false;
						info = info + "\n<font color=red size=3>Error : Production :" + p.getDocumentNo()
								+ " Not In Progress.\n"+p.getProcessMsg();
					}					 	      			
	      		}
	      		
	      		      		
		      	if (IsCommit == true)
				{
					trx.commit();
					info = "Production Created Successfully. Document No : "+p.getDocumentNo();
					info=info+"<br>"
							+ "<font color=blue face=verdana>Make sure your printer is ready."
							+ "</font><br><font size=2 face=verdana></n>";
					FDialog.error(m_WindowNo, form, "Message", info);
					//clearAll();
				}
				else
				{
					System.out.println(":========Transaction rollbacking start=============");
					try{
						trx.rollback();
						info = info+ " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}
			}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			try{
				trx.rollback();
				info = info+" Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());
		}
		finally
		{
			if(trx != null)
		    {
	        	trx.close();
	     		trx = null;
		    }
			addReqList();
			clearall();
		}
	}
	
	private int getproduced_attr_ID(int m_ProductionBatch_ID, String m_trxName) {
		
		Timestamp mfgDate = null;
		Timestamp expiryDate = null;
		
		if(MFG_Period_ID > 0) {
			MPeriod pr = new MPeriod(Env.getCtx(), MFG_Period_ID, null);
			mfgDate = pr.getStartDate();
		}
		if(Expiry_Period_ID > 0) {
			MPeriod pr = new MPeriod(Env.getCtx(), Expiry_Period_ID, null);
			expiryDate = pr.getEndDate();
		}
		
		
		int rec_ID=0;
		X_M_ProductionBatch productionbatch  = new X_M_ProductionBatch(Env.getCtx(), M_ProductionBatch_ID, get_TrxName());

		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), rec_ID, m_trxName);
		attr.setM_AttributeSet_ID(productionbatch.getM_Product().getM_AttributeSet_ID());
		KeyNamePair pp = attr.createLot(productionbatch.getM_Product_ID());
		MAttributeSet as = attr.getMAttributeSet();
		System.out.println("attr "+attr.getLot());
		attr.save();
		
		if ( as.isLot())
		{
			attr.setLot (pp.getName());
			
		}
		MAttribute[] attributes = as.getMAttributes(true);
		
		//MAttribute[] attributes = as.getMAttributes(!m_productWindow);
		MAttribute.set_TrxName(attributes, m_trxName);
		for (int i = 0; i < attributes.length; i++)
		{
			if (MAttribute.ATTRIBUTEVALUETYPE_List.equals(attributes[i].getAttributeValueType()))
			{
				
			}
			else if (MAttribute.ATTRIBUTEVALUETYPE_Number.equals(attributes[i].getAttributeValueType()))
			{
				
			}
			else if (MAttribute.ATTRIBUTEVALUETYPE_Date.equals(attributes[i].getAttributeValueType()))
			{
				
				MAttribute at =  (MAttribute) attributes[i];
				if(at.getName().toLowerCase().contains("mfg")) {
					attributes[i].setMAttributeInstance(attr.getM_AttributeSetInstance_ID(), mfgDate); //productionbatch.getmfgDate()
				}else {
					attributes[i].setMAttributeInstance(attr.getM_AttributeSetInstance_ID(), expiryDate); // productionbatch.getexpirydate()

				}
				
			}
			else if(MAttribute.ATTRIBUTEVALUETYPE_Reference.equals(attributes[i].getAttributeValueType()))
			{
				//setEditorValue(mandatory, attributes[i], m_editors.get(i));
			}
			else
			{
				MAttribute at =  (MAttribute) attributes[i];
				if(at.getName().toLowerCase().contains("batch")) {
				attributes[i].setMAttributeInstance(attr.getM_AttributeSetInstance_ID(), productionbatch.getBatchDocumentNo());
				}
			}
		}	//	for all attributes
		attr.setDescription ();
		attr.saveEx();
		rec_ID= attr.get_ID();
		
		return rec_ID;
		
	}

	private void clearall() {
		
		planline_ID =0;
		m_M_Product_ID = 0;
		mfgOrderQtyField.setValue("");
		mfgReceivedQtyField.setValue("");
		mfgProductionQtyField.setValue(null);
		
		mfgdateField.setValue(null);
		expdateField.setValue(null);
		
		MFGperiodField.setValue(null);
		MFG_Period_ID= 0;
		ExpiryperiodField.setValue(null);
		Expiry_Period_ID= 0;
		
		MFGProductField.removeAllItems();
		KeyNamePair[] keyProductNamePair = getMFGOrdersProduct(M_ProductionBatch_ID);
		for (int i = 0; i < keyProductNamePair.length; i++) {
			MFGProductField.appendItem(keyProductNamePair[i].getName(), keyProductNamePair[i]);
		}
		
	}

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++)
		{ 
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
			}
		}
		
		if(source == isfinalReceiveField) {
			
			if(isfinalReceiveField.isSelected()) {
				if(planline_ID <=0) {
					FDialog.error(m_WindowNo, form, "Error", "Select product");
					return;
				}
				
				X_M_ProductionBatchLine bline = new X_M_ProductionBatchLine(Env.getCtx(),planline_ID, null);					
				BigDecimal remainQty = bline.getQtyOrdered().subtract(bline.getProductionQty());
				if(remainQty == null)
					remainQty = Env.ZERO;
				
				mfgProductionQtyField.setValue(remainQty);
				
				productionqty=(BigDecimal)mfgProductionQtyField.getValue();
				addReqList();
				getLineData();
				for(int i= 0; i<lineListData.size();i++) {
					ArrayList ln=(ArrayList)lineListData.get(i);
					display_Line(ln, i+1);
				}
				
				
			}else {
				
				
			}			
		}
	}
	
	private void clearAll(){
			addReqList();
	}
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected
	
	private KeyNamePair[] getMFGOrdersProduct(int M_ProductionBatch_ID) {
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		String sql = null;
		sql = "select distinct m_productionbatchLine_id ,mp.value||'-' || mp.name \n"
				+ "from(\n"
				+ "select pbl.m_productionbatchLine_id,pbl.m_product_id,pbl.m_productionbatchLine_id||'-'||pbl.batchdocumentno as mfgno,"
				+ "p.name as product,pbl.qtyordered,pbl.productionqty,"
				+ "(pbl.qtyordered-pbl.productionqty) as raminqty\n"
				+ "from m_productionbatchline pbl\n"
				+ "join m_product p on(pbl.m_product_id=p.m_product_id)\n"
				+ "where pbl.m_productionbatch_ID="+M_ProductionBatch_ID+"\n and pbl.IsComplete ='N' "
				+ ") as p "
				+ " join M_product mp on(mp.m_product_id = p.m_product_id) "
				+ " where raminqty>0";

		return DB.getKeyNamePairs(sql, true);
	} // getMFGOrders.
	
	private KeyNamePair[] getMFGOrders() {
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sql = null;
		/*
		sql = "select distinct m_productionbatchLine_id,mfgno\n"
				+ "from(\n"
				+ "select pbl.m_productionbatchLine_id,pbl.m_product_id,pbl.m_productionbatchLine_id||'-'||pbl.batchdocumentno as mfgno,"
				+ "p.name as product,pbl.qtyordered,pbl.productionqty,"
				+ "(pbl.qtyordered-pbl.productionqty) as raminqty\n"
				+ "from m_productionbatchline pbl\n"
				+ "join m_product p on(pbl.m_product_id=p.m_product_id)\n"
				+ "where pbl.m_product_id="+m_M_Product_ID+"\n"
				+ ") as p where raminqty>0";
				*/
		sql = "select distinct p.m_productionbatch_ID ,pdoc.documentno || '-' || coalesce(mfgno,'No Batch')|| '-' || code || '-' ||product as doc\n"
				+ " from(\n"
				+ "select pbl.m_productionbatch_ID,pbl.m_productionbatchLine_id,pbl.m_product_id, pbl.batchdocumentno as mfgno,p.name as product,pbl.qtyordered,pbl.productionqty,(pbl.qtyordered-pbl.productionqty) as raminqty\n"
				+ " , p.value as code"
				+ " from m_productionbatchline pbl\n"
				+ " join m_product p on(pbl.m_product_id=p.m_product_id)\n"
				+ " where pbl.isactive ='Y'  and pbl.batchdocumentno is not null"
				+ " and pbl.IsComplete ='N' \n"
				+ " and pbl.M_locator_ID in (select M_locator_ID from M_locator where m_warehouse_ID = "+loginWarHouse
				+ " )"
				+ " ) as p \n"
				+ " join m_productionbatch pdoc on(pdoc.m_productionbatch_ID = p.m_productionbatch_ID)\n"
				+ " where raminqty>0  and pdoc.docstatus ='CO' \n"
				+ " order by doc ";
		System.out.println("getMFGOrders::sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getMFGOrders.
	
	public ArrayList getLineData()
	{
		lineListData.clear();
		StringBuffer sql = new StringBuffer("");
		sql.append("select bom.m_product_id as bom_id,bom.name as bomproduct, pbl.qtybom as perunitqty"
				+ ",pbl.qtybom*("+productionqty+") as stdqty,pbl.qtybom*("+productionqty+")  as actualqty\n"
				+ ",pb.costAllocationPerc,pbl.costAllocationPerc,pbl.componentType \n"
				+ "from M_Product p\n"
				+ "join pp_product_bom pb on(p.M_Product_id=pb.M_Product_id)\n"
				+ "join pp_product_bomline pbl on(pb.pp_product_bom_id=pbl.pp_product_bom_id)\n"
				+ "join m_product bom on(pbl.m_product_id=bom.m_product_id)\n"
				+ "where p.ad_client_id<>11 and p.m_product_id="+m_M_Product_ID+" and p.isactive='Y'");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				ArrayList line = new ArrayList();

				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getBigDecimal(3));
				line.add(rs.getBigDecimal(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getBigDecimal(6));//main_prod cost allocation percent
				line.add(rs.getBigDecimal(7)); //bom_prod cost allocation percent
				line.add(rs.getString(8)); //component type

				lineListData.add(line);
			}
			DB.close(rs, pstmt);
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return lineListData;
	}
	
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	public String get_TrxName() {
		return m_trxName;
	} // getTrx
	
	//====================
	private BigDecimal getAvlQty(int prod_id, int loc_ID){

		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;
		MProduct prod = new MProduct(Env.getCtx(),prod_id,null);

		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  M_StorageOnHand s "+
				" WHERE  s.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +prod_id +
				" AND s.M_Locator_ID="+loc_ID+
				" and s.qtyonhand > 0 "
				);
		
		if(prod.getM_AttributeSet_ID()  > 0) {
			sql.append( "AND s.M_attributesetinstance_ID > 0 " );
		}

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;	
	}
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{		
		
		String sql = ""
			+"SELECT M_Warehouse_ID,Name  FROM  M_Warehouse  " +
					"WHERE  isActive='Y' "
					+" and AD_Org_ID="+orgId
					+" ORDER BY Name";//17 June 09
		////System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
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
	
	private BigDecimal getAvlQtyWithAttrib(int prod_id, int locator_ID, int attributeSetInstance_ID){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		String extq = "";
		if(attributeSetInstance_ID > 0) {
			extq="  AND M_AttributeSetInstance_ID = "+attributeSetInstance_ID +" ";
		}
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w "+
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "+
				" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +prod_id +
				" AND l.M_Locator_ID="+locator_ID+
				extq+
				" and s.qtyonhand > 0 "
				);

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;
	
	}
	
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
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getfunction()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID="+AD_Client_ID+") ";	;	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	private int  getDocType_ID(String docname){
		
		int docType_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append(
				"SELECT C_DocType_ID FROM C_DocType WHERE AD_Client_ID="+AD_Client_ID
				+" and name like '"+docname+"' and isActive='Y' ");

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
	
	private KeyNamePair[] getPeriod(int C_Year_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Period_ID,name,periodno from C_Period "
				+ " where ad_client_id="+AD_Client_ID
				//+" and C_Year_ID = "+C_Year_ID
				+ " order by periodno ";

		return DB.getKeyNamePairs(sql,true);
	}
	
}