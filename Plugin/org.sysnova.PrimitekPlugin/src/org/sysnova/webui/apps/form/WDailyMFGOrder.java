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
package org.sysnova.webui.apps.form;


import static org.compiere.model.SystemIDs.COLUMN_FACT_ACCT_M_PRODUCT_ID;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Combobox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.GridWindow;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MForecastLine;
import org.compiere.model.MLocation;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.PO;
import org.sysnova.model.X_M_ProductionBatch;
import org.sysnova.model.X_T_EmailBox;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProductionCreate;
import org.sysnova.process.ProductionCreateBatch;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;
import org.zkoss.zul.Hlayout;
import org.zkoss.zul.North;
import org.zkoss.zul.Separator;
import org.zkoss.zul.South;

public class WDailyMFGOrder extends CustomViewFormFactory implements IFormController, EventListener, ValueChangeListener,WTableModelListener

	{

	private CustomForm form = new CustomForm();

	//=============================
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label locatorLabel = new Label();
	private Listbox locatorField = new Listbox();
	int ad_warehouse_id=0;
	int M_Locator_ID=0;
	//=============================
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame frame
	 */
	public WDailyMFGOrder()
	{
		Env.setContext(Env.getCtx(), form.getWindowNo(), "IsSOTrx", "N");   //  defaults to no
		try
		{
			 dynInit();
			 int StatusID =getStatusID();
			 System.out.println("StatusID::"+StatusID);
			 if(StatusID==0)
			 {
				String sms="Don't Login with * Organization"; 
				FDialog.error(m_WindowNo,sms, "Error");
				return ;
				 
			 }
			 else{
				 /**
				  * Rifat Added 19-16-2014
				  * User should not login With Wrong Warehouse
				  */
	
				 int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
				 MWarehouse wh=new MWarehouse(Env.getCtx(),loginWarHouse,null);
				 /*if(!wh.getName().endsWith("WIP WH")){
					 String sms="You Need To Login With WIP Warehouse"; 
					 FDialog.error(m_WindowNo,sms, "Error");
					 return ;	 
				 }
				 findResource(loginWarHouse);*/
				 
				 /**
				  * Shanzida Added 20-01-2024
				  * Shetu Pesticides Limited,Semco Corporation Limited,Naafco (Pvt.) Limited
				  * then all WIP like Warehouse
				  **/
				 int AD_Org_ID1=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
				 
				//if(!wh.getName().contains("WIP"))
				if(!wh.get_ValueAsBoolean("isProductionWH"))
				{
					 String sms="You Need To Login With Production Warehouse"; 
					 FDialog.error(m_WindowNo,sms, "Error");
					 return ;	 
				}				 
				
				 findResource(loginWarHouse);
			 }
			
			zkInit();
			findForcastList();
			southPanel.appendChild(new Separator());
			southPanel.appendChild(statusBar);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	//
	int statusID=0; 
	private Borderlayout mainLayout = new Borderlayout();
	private Panel parameterPanel = new Panel();
	private Panel allocationPanel = new Panel();
	private Grid parameterLayout = GridFactory.newGridLayout();
	private Label bpartnerLabel = new Label();
	private WSearchEditor bpartnerSearch = null;
	private WPAttributeEditor attrributeSearch = null;
	private Label mProductLabel = new Label();
	private Label minoutLabel = new Label("MR No");
	private WSearchEditor mProductSearch = null;
	private WSearchEditor minoutSearch = null;
	private WListbox varianceTable = ListboxFactory.newDataTable();
	private WListbox costElementTable = ListboxFactory.newDataTable();
	private Borderlayout infoPanel = new Borderlayout();
	private Panel paymentPanel = new Panel();
	private Panel invoicePanel = new Panel();
	private Label paymentLabel = new Label();
	private Label invoiceLabel = new Label();
	private Borderlayout paymentLayout = new Borderlayout();
	private Borderlayout invoiceLayout = new Borderlayout();
	private Label paymentInfo = new Label();
	private Label invoiceInfo = new Label();
	private Grid allocationLayout = GridFactory.newGridLayout();
	private Label differenceLabel = new Label();
	private Textbox differenceField = new Textbox();
	private Button processButton = new Button();
	private Button refreshButton = new Button();
	private Label currencyLabel = new Label();
	private WTableDirEditor currencyPick = null;
	private Checkbox multiCurrency = new Checkbox();
	private Label chargeLabel = new Label();
	private WTableDirEditor chargePick = null;
	private Label DocTypeLabel = new Label();
	private WTableDirEditor DocTypePick = null;
	private Label allocCurrencyLabel = new Label();
	private Hlayout statusBar = new Hlayout();
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Label forcastLabel = new Label("Forcast");
	private Checkbox autoWriteOff = new Checkbox();
	private Label organizationLabel = new Label();
	private WTableDirEditor organizationPick;
	private Combobox forcastPickcombo = new Combobox();
	private Panel southPanel = new Panel();
	public DecimalFormat format = DisplayType.getNumberFormat(DisplayType.Amount);
	private Label qtyLabel = new Label("Quantity");
	private Label qtyValueLabel = new Label("0.00");
	private Label mrDateLabel = new Label("MR Date");
	private Label mrDateValueLabel = new Label("--");
	private Label poNoLabel = new Label("PO No");
	private Label poNoValueLabel = new Label("--");
	private Label resourceLabel = new Label("Plant");
	private Combobox resourcePickcombo = new Combobox();
	/**
	 *  Static Init
	 *  @throws Exception
	 */
	private void zkInit() throws Exception
	{
		//
		form.appendChild(mainLayout);
		ZKUpdateUtil.setWidth(mainLayout, "99%");
		ZKUpdateUtil.setHeight(mainLayout, "100%");
		dateLabel.setText("MO Date");
		mProductLabel.setText(Msg.getMsg(Env.getCtx(), "Product"));
		//
		parameterPanel.appendChild(parameterLayout);
		allocationPanel.appendChild(allocationLayout);
		
		paymentLabel.setText(" " + Msg.translate(Env.getCtx(), "Product Forcast Details"));
		invoiceLabel.setText(" " + Msg.translate(Env.getCtx(), "Purchase Variance"));
		paymentPanel.appendChild(paymentLayout);
		invoicePanel.appendChild(invoiceLayout);
		invoiceInfo.setText(".");
		paymentInfo.setText(".");
		chargeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_Charge_ID"));
		DocTypeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_DocType_ID"));	
		differenceLabel.setText(Msg.getMsg(Env.getCtx(), "Batch Status"));
		differenceField.setText("No Data");
		differenceField.setReadonly(true);
		differenceField.setStyle("text-align: right");
		processButton.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Create Manufacturing Plan")));
		processButton.addActionListener(this);
		refreshButton.addActionListener(this);
		refreshButton.setAutodisable("self");
		multiCurrency.addActionListener(this);
		allocCurrencyLabel.setText(".");
		
		North north = new North();
		north.setStyle("border: none");
		mainLayout.appendChild(north);
		north.appendChild(parameterPanel);
		
		Rows rows = null;
		Row row = null;
		
		ZKUpdateUtil.setWidth(parameterLayout, "95%");
		rows = parameterLayout.newRows();
		row = rows.newRow();
				
		orgLabel.setStyle("font-weight:bold;");
		orgLabel.setValue("Organization");
		row.appendCellChild(orgLabel,1);
		row.appendCellChild(orgField.getComponent(),2);
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		forcastLabel.setStyle("font-weight:bold;");
		row.appendCellChild(forcastLabel.rightAlign(),1);
		row.appendCellChild(forcastPickcombo,3);
		ZKUpdateUtil.setWidth(forcastPickcombo, "100%");
			
		locatorLabel.setValue("Locator");
		KeyNamePair[] locatorKeyNamePair = getLocators(""+ad_warehouse_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			if(locatorKeyNamePair!=null && locatorKeyNamePair.length ==2)
			{	
				if(locatorKeyNamePair[i].getKey() !=-1)
				{
					M_Locator_ID=locatorKeyNamePair[i].getKey();
				}
			}
		}
		if(locatorKeyNamePair!=null && locatorKeyNamePair.length ==2)
		{	
			locatorField.setSelectedIndex(1);
		}
		//locatorField.setEnabled(false);
		row.appendCellChild(locatorLabel.rightAlign(),1);
		row.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		locatorLabel.setStyle("font-weight:bold;");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
	//	row.appendCellChild(resourceLabel.rightAlign());
	//	row.appendCellChild(resourcePickcombo,1);
		
		dateLabel.setStyle("font-weight:bold;");
		row.appendCellChild(dateLabel.rightAlign(),1);
		row.appendCellChild(dateField.getComponent(),2);
		
		South south = new South();
		south.setStyle("border: none");
		mainLayout.appendChild(south);
		
		/*
		south.appendChild(southPanel);
		southPanel.appendChild(allocationPanel);
		allocationPanel.appendChild(allocationLayout);
		ZKUpdateUtil.setHflex(allocationLayout, "min");
		rows = allocationLayout.newRows();
		row = rows.newRow();
		//ZKUpdateUtil.setHflex(processButton, "true");
		Label emptyLabel = new Label("test");
	//	row.appendCellChild(emptyLabel, );
		row.appendCellChild(processButton);
		*/
		
		Panel southPanel = new Panel();
		southPanel.setStyle("text-align: right;");
		south.appendChild(southPanel);
		processButton.addEventListener(Events.ON_CLICK, this);
		southPanel.appendChild(processButton);
		processButton.setStyle("font-weight: bold; color: blue;");
							
		paymentPanel.appendChild(paymentLayout);
		ZKUpdateUtil.setWidth(paymentPanel, "100%");
		ZKUpdateUtil.setHeight(paymentPanel, "100%");
		ZKUpdateUtil.setWidth(paymentLayout, "100%");
		ZKUpdateUtil.setHeight(paymentLayout, "100%");
		paymentLayout.setStyle("border: none");
		
		north = new North();
		north.setStyle("border: none");
		paymentLayout.appendChild(north);
		north.appendChild(paymentLabel);
		paymentLabel.setStyle("font-weight: bold; color: blue;");
		
		south = new South();
		south.setStyle("border: none");
		paymentLayout.appendChild(south);
		south.appendChild(paymentInfo.rightAlign());
		Center center = new Center();
		paymentLayout.appendChild(center);
		center.appendChild(costElementTable);
		ZKUpdateUtil.setWidth(costElementTable, "99%");
		center.setStyle("border: none");
		
		center = new Center();
		mainLayout.appendChild(center);
		center.appendChild(infoPanel);
		ZKUpdateUtil.setHflex(infoPanel, "1");
		ZKUpdateUtil.setVflex(infoPanel, "1");
		
		infoPanel.setStyle("border: none");
		ZKUpdateUtil.setWidth(infoPanel, "100%");
		ZKUpdateUtil.setHeight(infoPanel, "100%");
		
		north = new North();
		north.setStyle("border: none");
		ZKUpdateUtil.setHeight(north, "95%");
		infoPanel.appendChild(north);
		north.appendChild(paymentPanel);
		north.setSplittable(true);
	}   //  jbInit

	/**
	 *  Dynamic Init (prepare dynamic fields)
	 *  @throws Exception if Lookups cannot be initialized
	 */
	public void dynInit() throws Exception
	{
		//  Currency
		forcastPickcombo.addEventListener(Events.ON_CHANGE, this);
		resourcePickcombo.addEventListener(Events.ON_CHANGE, this);
		
		int AD_Column_ID = COLUMN_FACT_ACCT_M_PRODUCT_ID;        //  COLUMN_C_INVOICELINE_M_PRODUCT_ID = 3840;
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID, DisplayType.Search);
		mProductSearch = new WSearchEditor("M_Product_ID", false, false, true, lookupProduct);
		mProductSearch.addValueChangeListener(this);

		AD_Column_ID = 3521;        //  M_InOut_ID = 3840;
		MLookup lookupM_InOut = MLookupFactory.get (Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID, DisplayType.Search);
		minoutSearch = new WSearchEditor("M_InOut_ID", false, false, true, lookupM_InOut);
		minoutSearch.addValueChangeListener(this);
		
		//  Date set to Login Date
		Calendar cal = Calendar.getInstance();
		cal.setTime(Env.getContextAsDate(Env.getCtx(), "#Date"));
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		dateField.setValue(new Timestamp(cal.getTimeInMillis()));
		differenceField.setText(" No Data");
	
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		 int status_id=0;
		 for (int i = 0; i < orgL.getSize(); i++)
	     {
	         Object obj = orgL.getElementAt(i);
	         if (obj instanceof KeyNamePair)
	         {
	        	 KeyNamePair lookupKNPair = (KeyNamePair) obj;
	             int y=lookupKNPair.getKey();
	             if(orgL.getSize()==2 && y!=-1)
	             {
	             	AD_Org_ID=lookupKNPair.getKey();
	             }
	         }
	     }
		 if(AD_Org_ID > 0 )
		 {
			 status_id=2;
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
			
		ad_warehouse_id=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

			
	}   //  dynInit
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	/**************************************************************************
	 *  Action Listener.
	 *  - MultiCurrency
	 *  - Allocate
	 *  @param e event
	 */
	int forcastPickcomboID=-1;
	int S_Resource_IDcomboo=0;
	public void onEvent(Event e)
	{
		log.config("");
		//	Allocate
		if (e.getTarget().equals(forcastPickcombo))
		{
			ForcastDetailsdata.clear();
			forcastPickcomboID=-1;
			String lotdes=forcastPickcombo.getText();
			forcastPickcomboID=forcastPickcombo.getSelectedIndex();
			if(forcastPickcomboID>-1){
				Vector vv=(Vector)forcastInfodata.get(forcastPickcomboID);
				int M_Forecast_ID = ((Integer)vv.get(0)).intValue();
				getForcastDetails(M_Forecast_ID);
			}
			if(ForcastDetailsdata.size()>0){
				loadForcastDeatils();
			}
			else{
				FDialog.error(m_WindowNo, "Forcast Line Not Found. ");
				loadForcastDeatils();
			}
		}
		else if (e.getTarget().equals(processButton))
		{
			CreateMOCheck();
		}
		else if (e.getTarget().equals(refreshButton))
		{
			//loadBPartner();
		}
		else if(e.getTarget().equals(locatorField))
		{
			M_Locator_ID = 0;
			ListItem listitemWareHouse = locatorField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}									
		}
	}   //  actionPerformed
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialPhysicalInventory))
		{
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}
	HashMap MO_OrderMap=new HashMap();
	HashMap forcastLineMap=new HashMap();
	
	int C_Period_ID=0;
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName=Trx.createTrxName("DMO");
	
	int production_id=0;
	String productionDocNo="";
	public void CreateMOCheck(){

		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if(forcastInfodata.size()==0){
			FDialog.warn(form.getWindowNo(), " No Forcast Details Data found");
			return;
		}
		try {
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, isPeriodOpen);
				return ;
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		C_Period_ID=0;
		String sql = 	" select c_period_id, name from c_period where" +
				" '" +DateTrx+
				"'::date between startdate and enddate" +
				" and ad_client_id = "+AD_Client_ID;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					C_Period_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (SQLException e)
		{
			FDialog.error(m_WindowNo, "C_Period_ID Not Found For Date: "+DateTrx);
			return;
		}
		if(C_Period_ID<1){
			FDialog.error(m_WindowNo, "C_Period_ID Not Found For Date: "+DateTrx);
			return;
		}
		int docTypeMO_ID = getDocType(MDocType.DOCBASETYPE_ManufacturingOrder, AD_Org_ID);
		if(docTypeMO_ID<1){
			FDialog.error(m_WindowNo, "Document Type 'Manufacturing Order' Not Found");
			return;
		}
		
		if(M_Locator_ID <= 0) {
			FDialog.error(m_WindowNo, "Select Locator");
			return;
		}
		
		/*
		int resourceComboID=0;
		int S_Resource_ID=0;
		String lotdes=resourcePickcombo.getText();
		resourceComboID=resourcePickcombo.getSelectedIndex();
		if(resourceComboID>=0){
			Vector vv=(Vector)resourcedata.get(resourceComboID);
			S_Resource_ID = ((Integer)vv.get(0)).intValue();
			if(S_Resource_ID<1){
				FDialog.error(m_WindowNo, "No Plant Found");
				return;
			}
		}
		else{
			FDialog.error(m_WindowNo, "Select Plant");
			return;
		}
		*/
		
		String givenProductList_msg="";
		    givenProductList_msg="<br><table border='-1'>" +
				"<tr BGCOLOR='#FFFF00'>"
				+ "<td><font size=2>Product Code</font></td>"
				+ "<td><font size=2>Product Name</font></td>"
				//+ "<td><font size=2>Qty Required</font></td>"
				+ "<td><font size=2>Batch Size</font></td>"
				//+ "<td><font size=2>No of<br> Batch</font></td>"
				+ "<td><font size=2>Plan Qty</font></td>"
				+"</tr>";
		    
		BigDecimal totalQty=Env.ZERO;
			
		
		boolean isSelected=false;
		MO_OrderMap.clear();
		forcastLineMap.clear();
		
		for (int i = 0; i < ForcastDetailsdata.size(); i++)
		{
			if (((Boolean)costElementTable.getValueAt(i, 0)).booleanValue()){
				isSelected=true;
				BigDecimal planqty = (BigDecimal)costElementTable.getValueAt(i, 11);
				int lineno = ((Integer)costElementTable.getValueAt(i, 1));
				if(planqty.compareTo(Env.ZERO)!=1){
					FDialog.error(m_WindowNo, "Planned Qty Should be Grater then Zero");
					return;
				}
				totalQty=totalQty.add(planqty);
				
				Vector Forcastline=(Vector)ForcastDetailsdata.get(lineno-1);
				int m_product_id = ((Integer)Forcastline.get(10)).intValue();
				int m_ForecastLine_ID = ((Integer)Forcastline.get(0)).intValue();
				BigDecimal batchSZ = product_batchSize (m_product_id);
				MProduct mp = new MProduct(Env.getCtx(),m_product_id, null );
				givenProductList_msg=  givenProductList_msg+" " +
					"<tr BGCOLOR='#FFFF00'>"
					+ "<td><font size=2>"+mp.getValue()+"</font></td>"
					+ "<td><font size=2> "+mp.getName()+ "</font></td>"
					//+ "<td><font size=2>Qty<br>Required</font></td>"
					+ "<td><font size=2> "+batchSZ+ "</font></td>"
					+ "<td><font size=2>"+planqty+"</font></td>"
					//+ "<td><font size=2>Short Qty</font></td>"
					+ "</tr>";
			    
			}
		}
		if(!isSelected){
			FDialog.warn(form.getWindowNo(), " No Forcast Details Selected");
			return;
		}
		
		givenProductList_msg=givenProductList_msg
				+"<tr BGCOLOR='#4E9200'><td colspan=3>"
				+ "<font size=2>Total Batches:</font></td>"
				+ "<td colspan=2><font size=3>"+totalQty.setScale(2, RoundingMode.HALF_UP)+"</font></td>"
						+ "</tr>";
		givenProductList_msg=givenProductList_msg+"</table>";
		
		
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
	    
	   
		
		try {
			FDialog.ask(m_WindowNo, form,"Manufacturing Plan Confirmation", ""+givenProductList_msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								
								createProductionOrderBatch();	
								clearAll();
							} 
							catch (Exception e) {
							}
						}
				}

				
				
			});
		} catch (Exception e) {
		}
	}
	
	private GridWindow m_mWindow = null;
	boolean commitok=true;
	/**
	 * Set Trx
	 * 
	 * @param trxName
	 *            transaction
	 */
	private String m_trxName = null;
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
	

	String retMsg="";
	/**
	 *  Table Model Listener.
	 *  - Recalculate Totals
	 *  @param e event
	 */
	public void tableChanged(WTableModelEvent e)
	{
		boolean isUpdate = (e.getType() == WTableModelEvent.CONTENTS_CHANGED);
		int row = e.getFirstRow();
		int col = e.getColumn();
	
		if (row < 0)
			return;
		
		boolean isInvoice = (e.getModel().equals(varianceTable.getModel()));
		boolean isAutoWriteOff = autoWriteOff.isSelected();
		String msg = null;
		
		ListModelTable model = isInvoice ? varianceTable.getModel() : costElementTable.getModel(); 
		model.updateComponent(row);
	}   //  tableChanged
	
	/**
	 *  Vetoable Change Listener.
	 *  - Business Partner
	 *  - Currency
	 * 	- Date
	 *  @param e event
	 */
	int m_AD_Org_ID=0;
	int m_C_Charge_ID=0;
	int m_C_DocType_ID=0;
	int m_C_BPartner_ID=0;
	int m_C_Currency_ID=0;
	int M_InOut_ID=0;
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (log.isLoggable(Level.CONFIG)) log.config(name + "=" + value);
		if (value == null && (!name.equals("C_Charge_ID")||!name.equals("C_DocType_ID") ))
			return;
		
		if (name.equals("M_InOut_ID") )
		{
			M_InOut_ID = value!=null? ((Integer) value).intValue() : 0;
			
			if(M_InOut_ID>1)
				findForcastList();
		}
	}   //  vetoableChange

	ArrayList forcastInfodata =new ArrayList();
	int AD_Org_ID=0;
	
	private void findForcastList() {
		AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
		forcastInfodata.clear();
		forcastPickcombo.removeAllItems();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		sql.append( " select distinct f.name,f.M_Forecast_ID from  M_Forecast f "+
		  "  join M_ForecastLine fl on (fl.M_Forecast_ID=f.M_Forecast_ID) "
		+ " where type='M' AND f.isactive='Y'"
		+ " AND f.AD_Org_ID="+AD_Org_ID
		+ "  and f.ad_client_Id="+AD_Client_ID
		+ " and fl.m_warehouse_id= "+loginWarHouse
		//+ " order by name "
		+ " order by f.M_Forecast_ID "
		 +"");
		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();	
					line.add(rs.getInt(2));
					line.add(rs.getString(1));
					forcastInfodata.add(line);
					forcastPickcombo.appendItem(""+rs.getString(1),i);
					i++;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	ArrayList resourcedata =new ArrayList();
	
	private void findResource( int m_warehouse_ID) {
		resourcedata.clear();
		resourcePickcombo.removeAllItems();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select name,S_Resource_ID,* from S_Resource where"
				+ " m_warehouse_ID="+m_warehouse_ID
				+ " And manufacturingresourcetype='PT' and isActive='Y'"
				+ " order by name"
				+" ");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();	
					line.add(rs.getInt(2));
					line.add(rs.getString(1));
					resourcedata.add(line);
					resourcePickcombo.appendItem(""+rs.getString(1),i);
					i++;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	private void getForcastDetails(int M_Forecast_ID) {
		ForcastDetailsdata.clear();
		StringBuffer sql = new StringBuffer("");
		int m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select m_ForecastLine_ID,p.value,p.name,CAST(datepromised as DATE),"
				+ " round(COALESCE(qty,0),1) as forecastqty,round(COALESCE(qtycalculated,0),1) ordered ,"
				+ " round(COALESCE(sum(s.qtyonhand),0),1),round(COALESCE((pl.order_qty),0),1),u.x12de355,"
				+ " round(COALESCE(p.unitsperpallet,0)),fl.m_product_ID from m_ForecastLine fl"
				+ " join m_product p on (fl.m_product_ID=p.m_product_ID) "
				+ " join c_uom u on (u.c_uom_ID=p.c_uom_ID)"
				+ " left join PP_Product_Planning pl on (pl.m_product_ID=p.m_product_ID)"
				+ " left join m_storageonhand s on (s.m_product_ID=p.m_product_ID and s.ad_org_Id=fl.ad_org_Id and s.M_locator_ID ="+M_Locator_ID+")"
				+ " where  M_Forecast_ID="+M_Forecast_ID
				+ " and fl.M_Warehouse_ID="+m_M_Warehouse_ID
				+ " and p.isactive='Y' and fl.ad_client_Id="+AD_Client_ID);
				MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
	        	
				MWarehouse wh=new MWarehouse(Env.getCtx(),m_M_Warehouse_ID,null);
				if(wh.getName().contains("Dry Fish")){
					//sql=sql.append(" and p.M_Product_Category_ID NOT IN (1000321,1000386)");
				}
				else if(wh.getName().contains("Fish")){
					//sql=sql.append(" and p.M_Product_Category_ID IN (1000321,1000386)");
				}
				else if(wh.getName().contains("Slaughtering")){
				}
				else{
				}
				
				sql=sql.append( " group by m_ForecastLine_ID,p.value,p.name,datepromised,qty,qtycalculated,pl.order_qty,u.x12de355,round(COALESCE(p.unitsperpallet,0)),fl.m_product_ID"
				+ " order by p.value");
 
		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();	
					line.add(rs.getInt(1));
					line.add(rs.getString(2));
					line.add(rs.getString(3));
					//line.add(rs.getString(4));
					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
					String reqDate = dateFormat.format(rs.getDate(4));
					line.add(reqDate);
					
					line.add(rs.getBigDecimal(5));
					line.add(rs.getBigDecimal(6));
					line.add(rs.getBigDecimal(7));
					line.add(rs.getBigDecimal(8));
					line.add(rs.getString(9));
					line.add(getUnitsPerPallet(rs.getInt(11)));
					line.add(rs.getInt(11));
					ForcastDetailsdata.add(line);
					
				}
			rs.close();
			pstmt.close();
			
			//FDialog.ask(form.getWindowNo(), form, "dfgdfgdfgdfgdfg");
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	public BigDecimal getUnitsPerPallet (int M_Product_ID){

		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		sql = new StringBuffer("");
		sql.append("  Select round(coalesce(sum(level_min) ,0),2) from M_Replenish"
				+ " where M_Product_ID="+M_Product_ID
				+ " and M_Warehouse_ID="+m_M_Warehouse_ID
				);
		
		////System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;
	
	}
	
	Vector<Vector<Object>> ForcastDetailsdata = new Vector<Vector<Object>>();
	BigDecimal costTotal=Env.ZERO;

	Vector<Vector<Object>> VarianceData = new Vector<Vector<Object>>();
	
	private void loadForcastDeatils()
	{
		//checkBPartner();
		int M_ForecastLine_ID =0;	
		
		Vector<Vector<Object>> data = new Vector<Vector<Object>>();;
		for (int i = 0; i < ForcastDetailsdata.size(); i++)
		{
			Vector costline=(Vector)ForcastDetailsdata.get(i);
			
			int prod_id = (Integer)costline.get(10);
			BigDecimal batchsz= product_batchSize (prod_id);
			M_ForecastLine_ID = (Integer)costline.get(0);
			
			Vector<Object> line = new Vector<Object>();
			line.add(new Boolean(false));
			line.add(i+1);//Item Code
			line.add(String.valueOf(costline.get(1)));//Item Code
			line.add(String.valueOf(costline.get(2)));//Item Name
		//	line.add(String.valueOf(costline.get(7))+" "+String.valueOf(costline.get(8)));//batch Size
			line.add(String.valueOf(batchsz.setScale(2, BigDecimal.ROUND_FLOOR))+" "+String.valueOf(costline.get(8)));//batch Size
			line.add(String.valueOf(costline.get(3)));//Date Promised
			//line.add(String.valueOf(costline.get(4)));//Forcast Qty
			line.add( ((BigDecimal)costline.get(4)).setScale(2, BigDecimal.ROUND_FLOOR) );//Forcast Qty
			//line.add(String.valueOf(costline.get(9)));//Safty Stock
			line.add( ((BigDecimal)costline.get(9)).setScale(2, BigDecimal.ROUND_FLOOR) );//Safty Stock
			//=MTD order
			//line.add(String.valueOf(costline.get(5)));//Already Ordere Qty
			BigDecimal MTDQty = getMTD(M_ForecastLine_ID);
			//line.add(String.valueOf(MTDQty));//Already Ordere Qty
			line.add ( MTDQty.setScale(2, BigDecimal.ROUND_FLOOR) );//Already Ordere Qty
			//end
			//line.add(String.valueOf(costline.get(6)));//OnHand Qty"
			line.add( ((BigDecimal)costline.get(6)).setScale(2, BigDecimal.ROUND_FLOOR) );//OnHand Qty"
			
			BigDecimal ForcastQty=(BigDecimal) (costline.get(4));
			BigDecimal OrdereQty=(BigDecimal) (costline.get(5));
			BigDecimal OnHand=(BigDecimal) (costline.get(6));
			BigDecimal saftyQty=(BigDecimal) (costline.get(9));
			BigDecimal PlannedQty=saftyQty.add(ForcastQty.subtract(OrdereQty.add(OnHand)));
			if(PlannedQty.compareTo(Env.ZERO)==1){
				line.add(PlannedQty);
				line.add(PlannedQty);	
			}
			else{
				line.add(Env.ZERO);
				line.add(Env.ZERO);	
			}
			data.add(line);
		}
		
		Vector<String> columnNames = getForcastDeatilsColumnNames();
		costElementTable.clear();
		costElementTable.getModel().removeTableModelListener(this);
		ListModelTable modelP = new ListModelTable(data);
		modelP.addTableModelListener(this);
		costElementTable.setData(modelP, columnNames);
		setcostElementColumnClass(costElementTable);
		statusBar.getChildren().clear();
	}   //  loadBPartner
	
	private BigDecimal getMTD(int m_ForecastLine_ID) {
		
		MForecastLine fcl = new MForecastLine(Env.getCtx(), m_ForecastLine_ID, null);
		BigDecimal qty  = Env.ZERO;
		
		String sql = " SELECT coalesce(sum(targetqty),0) FROM m_productionbatch"
				+ " WHERE C_Period_ID = "+fcl.getC_Period_ID()+" "
						+ " and M_product_ID = "+fcl.getM_Product_ID();
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	qty = rs.getBigDecimal(1);
            }          
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
        return qty;
	}

	public Timestamp allocDate = null;

	//  Index	changed if multi-currency
	private int         i_payment = 7;
	//
	private int         i_open = 6;
	private int         i_discount = 7;
	private int         i_writeOff = 8; 
	private int         i_applied = 9;
	private int 		i_overUnder = 10;
//	private int			i_multiplier = 10;
	private int         m_noInvoices = 0;
	private int         m_noPayments = 0;
	public BigDecimal	totalInv = Env.ZERO;
	public BigDecimal 	totalPay = Env.ZERO;
	public BigDecimal	totalDiff = Env.ZERO;
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public Vector<String> getForcastDeatilsColumnNames()
	{	
		//  Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
		columnNames.add("SL No"); //Msg.translate(Env.getCtx(), "Line")
		columnNames.add(Msg.translate(Env.getCtx(), "Product Code"));
		columnNames.add(Msg.translate(Env.getCtx(), "Product Name"));
		columnNames.add(Msg.translate(Env.getCtx(), "Batch Size"));
		columnNames.add(Msg.translate(Env.getCtx(), "Date Promised"));
		columnNames.add(Msg.translate(Env.getCtx(), "MFG Forecast Qty"));
		columnNames.add(Msg.translate(Env.getCtx(), "Safety Stock"));
		columnNames.add(Msg.translate(Env.getCtx(), "MTD Order"));
		columnNames.add("On Hand Qty");
		columnNames.add("Required Qty");
		columnNames.add("Plan Qty");
		return columnNames;
	}
	public void setcostElementColumnClass(IMiniTable costElementTable)
	{
		int i = 0;
		costElementTable.setColumnClass(i++, Boolean.class, false);         //  0-Selection
		costElementTable.setColumnClass(i++, String.class, true);
		costElementTable.setColumnClass(i++, String.class, true);
		costElementTable.setColumnClass(i++, String.class, true);
		costElementTable.setColumnClass(i++, String.class, true);
		costElementTable.setColumnClass(i++, String.class, true);
		costElementTable.setColumnClass(i++, String.class, true);
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.setColumnClass(i++, BigDecimal.class, false); 
	}
	protected int getDocType(String docBaseType, int AD_Org_ID)
	{
		MDocType[] docs = MDocType.getOfDocBaseType(Env.getCtx(), docBaseType);

		if (docs == null || docs.length == 0) 
		{
			String reference = Msg.getMsg(Env.getCtx(), "SequenceDocNotFound");
			String textMsg = "Not found default document type for docbasetype "+ docBaseType;
			return 0;
		} 
		else
		{
			for(MDocType doc:docs)
			{
				if(doc.getAD_Org_ID()==AD_Org_ID)
				{
					return doc.getC_DocType_ID();
				}
			}
			log.info("Doc Type for "+docBaseType+": "+ docs[0].getC_DocType_ID());
			return docs[0].getC_DocType_ID();
		}
	}

	private boolean callProcess( int record_id,String processname, Trx trx  )
	{
		boolean ok=false;
		ProcessInfo m_pi = null;
		int m_AD_Process_ID=0;
		String m_Name = null;
		
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT name,AD_Process_ID FROM AD_Process WHERE Name ilike '"+processname+"'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(2);
			}
			DB.close(rs, pstmt);
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
		}
		m_pi = new ProcessInfo (m_Name, m_AD_Process_ID); 
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(record_id);

		SvrProcess pp =null;
		pp=new ProductionCreateBatch();
		ok=pp.startProcess(Env.getCtx(), m_pi,trx);
		return ok;
		}
	
		private int getLoginWhLocator()
		{
			String sql ="select m_locator_id from m_locator where m_warehouse_id="+Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID")+"";
			return DB.getSQLValue(null, sql);
		}
		
	//=============== 
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  lower(value) not like '%replacement%' and isActive='Y' and M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value";	//17 June 09
					
		////System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	//end
		
	private BigDecimal product_batchSize(int prod_id) {

		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		MLocator loc = new MLocator(Env.getCtx(), M_Locator_ID, null);
		
		sql = new StringBuffer("");
		sql.append("  Select round(coalesce(sum(qtybatchsize) ,0),2) from M_Replenish"
				+ " where M_Product_ID="+prod_id
				+ " and M_Warehouse_ID="+loc.getM_Warehouse_ID()
				);
		
		////System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;	
	}
	
	//===============================ayesha
	private void createProductionOrderBatch() {
		
		try
		{
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			Boolean isCommit=true;
			String trxName = Trx.createTrxName("PBO");	
			Trx localTrx = Trx.get(trxName, true);	
			localTrx.setDisplayName(getClass().getName()+"_onSave");
			Timestamp DateTrx = (Timestamp)dateField.getValue();

			String savemsg ="";
			
			try
			{
				//================save PBO
				
				boolean isSelected=false;
				MO_OrderMap.clear();
				forcastLineMap.clear();
				int period_ID=0;
				for (int i = 0; i < ForcastDetailsdata.size(); i++)
				{
					if (((Boolean)costElementTable.getValueAt(i, 0)).booleanValue()){
						isSelected=true;
						BigDecimal planqty = (BigDecimal)costElementTable.getValueAt(i, 11);
						int lineno = ((Integer)costElementTable.getValueAt(i, 1));
						if(planqty.compareTo(Env.ZERO)!=1){
							FDialog.error(m_WindowNo, "Planned Qty Should be Grater then Zero");
							return;
						}
						Vector Forcastline=(Vector)ForcastDetailsdata.get(lineno-1);
						int m_product_id = ((Integer)Forcastline.get(10)).intValue();
						int m_ForecastLine_ID = ((Integer)Forcastline.get(0)).intValue();
						
						if (!forcastLineMap.containsKey(m_ForecastLine_ID)){
							forcastLineMap.put(m_ForecastLine_ID,planqty);
						}
						MProduct mp = new MProduct(Env.getCtx(),m_product_id, null );
						MForecastLine fcl = new MForecastLine(Env.getCtx(), m_ForecastLine_ID, null);

						X_M_ProductionBatch p=new X_M_ProductionBatch(Env.getCtx(), 0, localTrx.getTrxName());
						p.setAD_Org_ID(AD_Org_ID);
						//p.setM_Locator_ID(getLoginWhLocator());
						p.setM_Locator_ID(M_Locator_ID);
						p.setTargetQty(planqty);
						p.setM_Product_ID(m_product_id);
						p.setMovementDate(DateTrx);
						p.setC_DocType_ID(1000035);
						p.setbatch_type("2");
						p.setC_UOM_ID(mp.getC_UOM_ID());
						p.setDocStatus("CO");
						p.setC_Period_ID(fcl.getC_Period_ID());

						if(!p.save()) {
							isCommit= false;
						}else {
							production_id=p.get_ID();
							productionDocNo=p.getDocumentNo();
							
							
							//===========call process
							String processname ="Process Production Batch";
							boolean created=callProcess(production_id,processname,localTrx);
							if(created)
							{
								savemsg=savemsg+ "Production Plan with Document No:"+productionDocNo;
								//form.dispose();
							}else {
								isCommit= false;
							}
							
							//end
						}
						
						//==============send mail (WMOA)
						/*if(isCommit) {
							sendmail(p,localTrx.getTrxName());
						}*/				
						//end 
					}
				}
				
				if (isCommit) 
				{
					localTrx.commit();
					FDialog.info(form.getWindowNo(), form,"Production Plan  saved Successfully.<br>"+savemsg);
				}
				else
				{
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, "Production Plan not saved.Please try Again. <br>");
				}
				
			}catch(Exception ex)
			{
				try
				{
					///trx.getConnection().rollback(sp1);
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, "Production Plan not saved.Please try Again. <br>");
					
				}
				catch(Exception e1)
				{
					//System.out.println("Excep111"+e1.getMessage());
				}
				FDialog.info(form.getWindowNo(), form, "Production Plan not saved.Please try Again.");
			
			}
			finally 
			{
				localTrx.close();
			}			
	
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
		}		
	}
	
	

	private void clearAll() {
		forcastPickcomboID=forcastPickcombo.getSelectedIndex();
		if(forcastPickcomboID>-1){
			Vector vv=(Vector)forcastInfodata.get(forcastPickcomboID);
			int M_Forecast_ID = ((Integer)vv.get(0)).intValue();
			getForcastDetails(M_Forecast_ID);
		}
		if(ForcastDetailsdata.size()>0){
			loadForcastDeatils();
		}		
	}

	//end
	

	private void sendmail(X_M_ProductionBatch p, String trxName) {
		
		int AD_Client_ID =Env.getAD_Client_ID(Env.getCtx());
		//PO mo = p;
		// get user from window
		boolean isuserfound = false;
		ArrayList usrList = new ArrayList();
		String sql = "select usr.emailto_ID " 
				+ " from T_SetupEmail emailtype "
				+ " join T_SetupEmailUser usr on ( usr.T_SetupEmail_ID = emailtype.T_SetupEmail_ID ) "
				+ "join T_SetupEmailType set on (set.T_SetupEmailType_ID = emailtype.T_SetupEmailType_ID ) "
				+ " join AD_User usr2 on (usr2.AD_User_ID = usr.emailto_ID )"
				+ " where"
				+ " 	set.value ='WMOA'  "
				+ "		and usr.isActive ='Y'  and usr2.isActive ='Y'  "
				+ " "
				+ "  ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int user_id = rs.getInt(1);

				MUser to = MUser.get(Env.getCtx(), user_id);
				if (!to.isActive())
					continue;

				String toEMail = to.getEMail();
				if (toEMail == null || toEMail.length() == 0) {
					
				}else {
					usrList.add(user_id);
					isuserfound = true;
				}
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		if (isuserfound) {
			int mailText_ID = getMailTemplate("Waiting for MO approval", AD_Client_ID);
			
			if (mailText_ID > 0) {
				
				MMailText mailtext = new MMailText(Env.getCtx(), mailText_ID, null);
				
				String subject = mailtext.getMailHeader();
				String message = mailtext.getMailText(true);

				MOrg org = new MOrg(Env.getCtx(),p.getAD_Org_ID(), trxName);				
				Env.setContext(Env.getCtx(), "#OrgName",org.getName() );
				
				subject = Env.parseVariable(subject, p, get_TrxName(), true);
				message = Env.parseVariable(message, p, get_TrxName(), true);
				
				Env.setContext(Env.getCtx(), "#OrgName", "");
				
				for (int i = 0; i < usrList.size(); i++) {
					int AD_User_ID = (Integer) usrList.get(i);
					MUser to = new MUser(Env.getCtx(),AD_User_ID, trxName);
					String tomail = to.getEMail();
					
					X_T_EmailBox email= new X_T_EmailBox(Env.getCtx(),0, trxName);
					email.setRecord_ID(p.get_ID());
					email.setEMail(tomail);
					email.setSubject(subject);
					email.setIsHtml(true);
					email.setType(p.get_TableName());
					email.setText(message);
					email.setAD_User_ID(AD_User_ID);
					email.save();

				}
			} else {
				
			}						
		}		
	}
	
	private int getMailTemplate(String name, int client_ID) {
		int mailtext_id = 0;

		String sql = " Select R_MailText_ID " 
				+ " from  R_MailText " 
				+ " where 	AD_Client_ID=" + client_ID
				+ " and lower(name) = '" + name.toLowerCase() + "'" 
				+ " and isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				mailtext_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}

		return mailtext_id;
	}

}   //  VAllocation
