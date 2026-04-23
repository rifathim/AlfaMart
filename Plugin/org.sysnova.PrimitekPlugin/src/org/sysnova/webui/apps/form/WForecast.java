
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

/***********************************************************************
 * 																		*
 * @work- This form to create forecast from sales order                 *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       April 01 , 2018 								*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.util.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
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
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MDocType;
import org.compiere.model.MForecast;
import org.compiere.model.MForecastLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.MWarehouse;
import org.compiere.model.MYear;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;


public class WForecast extends CustomViewFormFactory implements IFormController, EventListener, ValueChangeListener
//public class WForecast extends ADForm implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WForecast.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList orderList = new ArrayList();
	private ArrayList m_qtyList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="FC";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	
	private Label yearLabel = new Label("Year"); 
	private Listbox yearField=new Listbox();
	
	private Label wareHouseLabel = new Label("Warehouse");
	private Listbox wareHouseField = new Listbox();
	
	private Label trxDateLabel = new Label("Date Promise");
	private WDateEditor trxDateField = new WDateEditor();
	
	private Label forecastTypeLabel = new Label("Forecast Type");
	private Listbox forecastTypeField = new Listbox();
	
	private Label periodLabel = new Label("Period"); 
	private Listbox periodField=new Listbox();
			
	int AD_Org_ID=0;

	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat();
	
	int m_M_Warehouse_ID=0;	
	int C_Year_ID=0;
	int forecast_type=0;
	int C_Period_ID=0;
	int M_Forecast_ID=0;
	
	//===============by ayesha
	private ArrayList m_PromiseDateList = new ArrayList();
	private ArrayList m_ProductionDateList = new ArrayList();
	
	//end

	private Button clearbtn = new Button("Clear Data");
	private ArrayList moveLineLabelList = new ArrayList();
	
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public WForecast()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 
			 AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
			 
			 if(AD_Org_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error", " Don't Login with * Organization .");
				return;
			 }

			 m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			 if(m_M_Warehouse_ID > 0){
				 MWarehouse wh=new MWarehouse(Env.getCtx(),m_M_Warehouse_ID,null);
				 //if(!wh.getName().contains("WIP"))
				 if(!wh.get_ValueAsBoolean("isProductionWH"))
				 {
					FDialog.error(m_WindowNo, form, "Error", " Please Login with Production Warehouse.");
					return;
				 }
			 }
			 else{
				FDialog.error(m_WindowNo, form, "Error", " Please Login with Production Warehouse.");
				return;
			 }

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Date set to Login Date
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));	
		
		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		
		AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(orgField.getComponent(),3);
		orgField.setValue(AD_Org_ID);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgField.setReadWrite(false);

		row1.appendCellChild(wareHouseLabel,1);
		wareHouseLabel.setStyle("font-weight: bold;");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		KeyNamePair[] wareHouseFieldKeyNamePair = getWareHouse();

		for (int i = 0; i < wareHouseFieldKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseFieldKeyNamePair[i].getName(), wareHouseFieldKeyNamePair[i]);
			if(wareHouseFieldKeyNamePair[i].getKey() == m_M_Warehouse_ID){
				wareHouseField.setSelectedIndex(i);
			}
		}
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addActionListener(this);
		wareHouseField.setStyle("width:250px;font-weight: bold;color:blue");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		wareHouseField.setEnabled(false);

		row1.appendCellChild(forecastTypeLabel,1);
		forecastTypeLabel.setStyle("font-weight: bold;");
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "Select"));
		list.add(new KeyNamePair(1, "Sales"));
		list.add(new KeyNamePair(2, "Purchase"));
		list.add(new KeyNamePair(3, "Manufacturing"));

        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        
		forecastTypeField.setRows(1);
		forecastTypeField.setMold("select");
		KeyNamePair[] forecastTypeFieldKeyNamePair = retValue;

		for (int i = 0; i < forecastTypeFieldKeyNamePair.length; i++)
		{
			forecastTypeField.appendItem(forecastTypeFieldKeyNamePair[i].getName(), forecastTypeFieldKeyNamePair[i]);	
			if(i==3){
				forecastTypeField.setSelectedIndex(i);
				forecast_type=3;
			}
		}
		forecastTypeField.setStyle("width:250px;font-weight: bold;color:blue");
		ZKUpdateUtil.setWidth(forecastTypeField, "100%");
		row1.appendCellChild(forecastTypeField,2);
		forecastTypeField.addActionListener(this);
		forecastTypeField.setEnabled(false);
		
		yearLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(yearLabel,1);
		yearField.setRows(1);
		yearField.setMold("select");
		KeyNamePair[] yearFieldKeyNamePair = getYear();

		for (int i = 0; i < yearFieldKeyNamePair.length; i++)
		{
			yearField.appendItem(yearFieldKeyNamePair[i].getName(), yearFieldKeyNamePair[i]);			
		}
		row1.appendCellChild(yearField,1);
		yearField.setStyle("width:200px;font-weight: bold;color:blue");
		yearField.addActionListener(this);
		ZKUpdateUtil.setWidth(yearField, "100%");
		//row1.appendChild(trxDateLabel);
		//row1.appendChild(trxDateField.getComponent());
		//row1 = rows.newRow();
		
		periodLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(periodLabel,1);
		periodField.setRows(1);
		periodField.setMold("select");
		KeyNamePair[] periodFieldKeyNamePair = getPeriod();

		for (int i = 0; i < periodFieldKeyNamePair.length; i++)
		{
			periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);			
		}
		row1.appendCellChild(periodField,1);
		periodField.addActionListener(this);
		periodField.setStyle("width:200px;font-weight: bold;color:blue");
		ZKUpdateUtil.setWidth(periodField, "100%");
		
		confirmPanel.setEnabled("Ok", true);
		
		clearbtn.setStyle("height: 33px; position:absolute ;right:50%; font-weight:bold;color: red");
		//clearbtn.setImage(ThemeManager.getThemeResource("images/Process24.png"));
		clearbtn.setVisible(true); 
		clearbtn.setEnabled(true);
		clearbtn.addEventListener(Events.ON_CLICK, this);
		confirmPanel.appendChild(clearbtn);
		
	}	//	createSelectionPanel
	
	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;
	
	private KeyNamePair[] getWareHouse()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select M_Warehouse_ID,name from M_Warehouse "
				+ " where ad_client_id="+AD_Client_ID
				+ " AND AD_Org_ID="+AD_Org_ID
				//+ " AND name like '%WIP%'"
				+" AND isProductionWH = 'Y'"
				+ " order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getYear()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Year_ID,fiscalyear from C_Year "
				+ " where ad_client_id="+AD_Client_ID
				+ " and isactive ='Y' "
				+ " order by fiscalyear ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Period_ID,name,periodno from C_Period "
				+ " where ad_client_id="+AD_Client_ID
				+" and C_Year_ID = "+C_Year_ID
				+ " order by periodno ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		form.getChildren().clear();

		m_selectionList.clear();

		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Select");
		grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);
				
		Caption title2 = new Caption("Product");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto");
		form.appendChild(grptotalPanel);
				
		confirmPanel.setStyle("height:30px; width:52.5%;top:92%; position:absolute; right:0%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	public void addOrder(){
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		m_qtyList.clear();
		
		m_PromiseDateList.clear();
		m_ProductionDateList.clear();
		moveLineLabelList.clear(); 
		
		Caption title2 = new Caption("Order");
		title2.setStyle("font-weight: bold;color:#FF0000");
		//grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:100%; overflow:auto");
		
		//grptotalPanelLayout.setStyle("height:98%; width:100%; overflow:hidden");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);
		//productColRow.appendChild(allSelectField);
		//allSelectField.addActionListener(this);
		
		t=new Label("SL No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
		
		t=new Label("Pack Size");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Sales Forecast");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Safety Stock");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
				
		t=new Label("Production On Hand");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Distribution On Hand");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Batch Size");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Forecast Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Promise Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Production Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
				
	}
	private void addOrderLine (Vector line, int sl)
	{
		productColRow =productRows.newRow();
		
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		//m_selectionList.add(cb);
		//productColRow.appendChild(cb);
		
		int prod_id=(Integer)line.get(0);
		BigDecimal batchSize=(BigDecimal)line.get(1);
		int forecastLine_id=(Integer)line.get(2);
		int forecastLine_ids=(Integer)line.get(3);
		
		
		productColRow.appendCellChild(new Label(""+sl),1);
		
		MProduct mp=new MProduct(Env.getCtx(),prod_id,null);

		String aa="";
		
        aa=String.valueOf(mp.getValue());
        Label t1=new Label(aa);
        
		if(forecastLine_id > 0){			
			productColRow.appendCellChild(t1,2);
			t1.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:green");
		}
		else {
			productColRow.appendCellChild(t1,2);
			t1.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		}		
		t1.addEventListener(Events.ON_CLICK, this);		
	    moveLineLabelList.add(t1);
	    
		        
        aa=String.valueOf(mp.getName());
       // productColRow.appendChild(new Label(aa));
		if(forecastLine_id > 0){
			Label t=new Label(aa);
			productColRow.appendCellChild(t,3);
			t.setStyle("color:green");
		}
		else
			productColRow.appendCellChild(new Label(aa),3);
		
		aa="";
		if(mp.getSKU() != null)
			aa =mp.getSKU();		
		productColRow.appendCellChild(new Label(aa),2);
		
		MUOM uom=new MUOM(Env.getCtx(),mp.getC_UOM_ID(),null);
        aa=uom.getName();  //uom.getUOMSymbol()
       // productColRow.appendChild(new Label(aa));
		if(forecastLine_id > 0){
			Label t=new Label(aa);
			productColRow.appendCellChild(t,1);
			t.setStyle("color:green");
		}
		else
			productColRow.appendCellChild(new Label(aa),1);

		
		BigDecimal demand=Env.ZERO; //sales forecast
		if(forecastLine_ids > 0){
			MForecastLine fcl=new MForecastLine(Env.getCtx(),forecastLine_ids,null);
			Label t=new Label(""+fcl.getQty().setScale(2, BigDecimal.ROUND_FLOOR));
			demand=fcl.getQty();
			productColRow.appendCellChild(t.rightAlign(),2);
			if(forecastLine_id > 0)
				t.setStyle("color:green");
		}
		else
			productColRow.appendCellChild(new Label(""+Env.ZERO.setScale(2, BigDecimal.ROUND_FLOOR)).rightAlign(),2);
			   
		BigDecimal UnitsPerPallet=getUnitsPerPallet(mp.get_ID()); //safety Stock
        aa=""+UnitsPerPallet.setScale(2, BigDecimal.ROUND_FLOOR);
        
      //  productColRow.appendChild(new Label(aa));
		if(forecastLine_id > 0){
			if(UnitsPerPallet!=null){
				demand=demand.add(UnitsPerPallet);
			}
			Label t=new Label(aa);
			productColRow.appendCellChild(t.rightAlign(),2);
			t.setStyle("color:green");
		}
		else
			productColRow.appendCellChild(new Label(aa).rightAlign(),2);
        
		
		BigDecimal onhandqty=product_Qty_Inhand (prod_id); //Production on Hand
		aa=""+onhandqty.setScale(2, BigDecimal.ROUND_FLOOR);
	      //  productColRow.appendChild(new Label(aa));
		if(forecastLine_id > 0){
			Label t=new Label(aa);
			productColRow.appendCellChild(t.rightAlign(),2);
			t.setStyle("color:green");
		}
		else
			productColRow.appendCellChild(new Label(aa).rightAlign(),2);
		
		BigDecimal onhanddistqty=product_Qty_Inhanddist (prod_id);
		aa=""+onhanddistqty.setScale(2, BigDecimal.ROUND_FLOOR);
	      //  productColRow.appendChild(new Label(aa));
		if(forecastLine_id > 0){
			Label t=new Label(aa);
			productColRow.appendCellChild(t.rightAlign(),2);
			t.setStyle("color:green");
		}
		else
			productColRow.appendCellChild(new Label(aa).rightAlign(),2);
		
		batchSize= product_batchSize (prod_id);
		if(forecastLine_id > 0){
			Label t=new Label(""+batchSize);
			productColRow.appendCellChild(t.rightAlign(),2);
			t.setStyle("color:green");
		}
		else
			productColRow.appendCellChild(new Label(""+batchSize).rightAlign(),2);
		
		
        BigDecimal reqQty=demand.subtract(onhanddistqty.add(onhandqty));
		WNumberEditor salesQty = new WNumberEditor();
		//salesQty.setValue(""+Env.ZERO.setScale(2, BigDecimal.ROUND_FLOOR));
		//salesQty.setWidth("70px");
		ZKUpdateUtil.setWidth(salesQty.getComponent(), "100%");
		//salesQty.setEnabled(false);
		productColRow.appendCellChild(salesQty.getComponent(),2);
		m_qtyList.add(salesQty);
		
		if(forecastLine_id > 0){
			MForecastLine fcl=new MForecastLine(Env.getCtx(),forecastLine_id,null);
			salesQty.setValue(""+fcl.getQty());
			//salesQty.setStyle("color:green");
		}
		else{
			if(reqQty.signum()==1){
				salesQty.setValue(""+reqQty);
				//salesQty.setStyle("color:green");
			}
		}
		
		//===============
		WDateEditor promiseDateField = new WDateEditor();
		productColRow.appendCellChild(promiseDateField.getComponent(),2);
		ZKUpdateUtil.setWidth(promiseDateField.getComponent(), "100%");
		if(forecastLine_id > 0){
			MForecastLine fcl=new MForecastLine(Env.getCtx(),forecastLine_id,null);
			promiseDateField.setValue(fcl.getDatePromised());
		}
		m_PromiseDateList.add(promiseDateField);
				
		WDateEditor productionDateField = new WDateEditor();
		productColRow.appendCellChild(productionDateField.getComponent(),2);
		if(forecastLine_id > 0){
			MForecastLine fcl=new MForecastLine(Env.getCtx(),forecastLine_id,null);
			productionDateField.setValue(fcl.get_Value("DateReceived"));
		}

		ZKUpdateUtil.setWidth(productionDateField.getComponent(), "100%");
		m_ProductionDateList.add(productionDateField);
		//=====================
		

	}	//	addDisplay
	
	private BigDecimal product_batchSize(int prod_id) {

		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		sql = new StringBuffer("");
		sql.append("  Select round(coalesce(sum(qtybatchsize) ,0),2) from M_Replenish"
				+ " where M_Product_ID="+prod_id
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

	public BigDecimal getUnitsPerPallet (int M_Product_ID){

		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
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
	
	
	public BigDecimal product_Qty_Inhand (int M_Product_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT round(coalesce(sum(s.qtyonhand) ,0),2)  AS QtyAvailable  " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_Storageonhand s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				" AND s.M_Product_ID = " +M_Product_ID+
			//	" AND W.name like '%WIP%'"
				" AND w.isProductionWH = 'Y'"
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
	
	public BigDecimal product_Qty_Inhanddist (int M_Product_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT round(coalesce(sum(s.qtyonhand) ,0),2)  AS QtyAvailable  " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_Storageonhand s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				" AND s.M_Product_ID = " +M_Product_ID+
				" AND W.name like '%Finished Goods Store%'"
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
	
	private ArrayList getOrderList()
	{
		ArrayList data1=new ArrayList();
		String type="";
		
		if(forecast_type == 1) type="S";
		if(forecast_type == 2) type="P";
		if(forecast_type == 3) type="M";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
        StringBuffer sql = new StringBuffer(
              " Select 	distinct mp.M_Product_ID,mp.value,0 as batchSize,fcl.M_ForecastLine_ID,fc.M_Forecast_ID,coalesce(fcls.M_ForecastLine_ID,0) "
            + " from M_Product mp "
        	+ " join M_Product_Category mc on (mc.M_Product_Category_ID=mp.M_Product_Category_ID) "
           // + " join PP_Product_Planning ppl on (mp.M_Product_ID=ppl.M_Product_ID and ppl.M_warehouse_Id= "+m_M_Warehouse_ID+") "
        	+ " left join M_ForecastLine fcl on (mp.M_Product_ID=fcl.M_Product_ID and fcl.C_Period_ID="+C_Period_ID+" and fcl.ad_org_id="+AD_Org_ID+" and fcl.M_Warehouse_ID="+m_M_Warehouse_ID+" and fcl.M_Forecast_ID ="+M_Forecast_ID+") "
        	+ " left join M_Forecast fc on (fc.M_Forecast_ID=fcl.M_Forecast_ID) "
        	+ " left join M_ForecastLine fcls on (mp.M_Product_ID=fcls.M_Product_ID and fcls.C_Period_ID="+C_Period_ID+" and fcls.ad_org_id="+AD_Org_ID+" and fcls.M_Warehouse_ID!="+m_M_Warehouse_ID
        							+ " and fcls.M_ForecastLine_ID in (select ln.M_ForecastLine_ID from \n"
        							+ "M_ForecastLine ln \n"
        							+ "join M_Forecast fcast on(fcast.M_Forecast_ID = ln.M_Forecast_ID) where fcast.type='S' )) "
            + " where mp.isactive='Y'  AND mp.isbom='Y' and mp.ad_client_ID="+AD_Client_ID
            + " and mp.M_Product_ID not in (select M_Product_ID from PP_Product_BOMLine where M_Product_ID=mp.M_Product_ID) "
            + " and mp.AD_Org_ID = "+AD_Org_ID
            +" 	and ((Select name from M_Product_Category where M_Product_Category_ID="
            + " (Select m_product_category_parent_id from M_Product_Category where m_product_category_id=mc.m_product_category_id)) like 'Finished Goods' "
            + " or mc.name like 'Finished Goods') "
            + " order by mp.value "
            );
        /*
        MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
        m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		MWarehouse wh=new MWarehouse(Env.getCtx(),m_M_Warehouse_ID,null);
		
		if(wh.getName().contains("Dry Fish")){
			sql=sql.append(" and mp.M_Product_Category_ID NOT IN (1000321,1000386)");
			sql=sql.append( " and ppl.order_Qty>0 and NULLIF(mp.group2, '')::int= 1000058"// 1000058= Dry Fish Factory Asulia
		            + " order by mp.value"
		           );
		}
		else if(wh.getName().contains("Fish")){
			sql=sql.append(" and mp.M_Product_Category_ID IN (1000321,1000386)");
			sql=sql.append( " and ppl.order_Qty>0 and NULLIF(mp.group2, '')::int= "+AD_Org_ID
		            + " order by mp.value"
		           );
		}
		else{
			sql=sql.append(" and mp.M_Product_Category_ID NOT IN (1000321,1000386)");
			sql=sql.append( " and ppl.order_Qty>0 and NULLIF(mp.group2, '')::int= "+AD_Org_ID
		            + " order by mp.value"
		           );
		}
        */
        
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(3));
				line.add(rs.getInt(4));
				line.add(rs.getInt(6));

				if(rs.getInt(5) > 0){
					M_Forecast_ID=rs.getInt(5);
				}
				
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data1;
	}
	
	private int getForecast()
	{
		int forecast_id=0;
		String type="";
		
		if(forecast_type == 1) type="S";
		if(forecast_type == 2) type="P";
		if(forecast_type == 3) type="M";

        StringBuffer sql = new StringBuffer(
              " Select fc.M_Forecast_ID from M_Forecast fc "
        	+ " left join M_ForecastLine fcl on (fc.M_Forecast_ID=fcl.M_Forecast_ID ) "
            + " where fcl.C_Period_ID="+C_Period_ID+""
            		+ " and fcl.ad_org_id="+AD_Org_ID+""
            				//+ " and fcl.M_Warehouse_ID="+m_M_Warehouse_ID
            + " and fc.ad_org_id="+AD_Org_ID
          //  + " and fc.forecast_type='"+type+"'"
          + " and fc.type='"+type+"'"
            + " and fc.C_Year_ID="+C_Year_ID
           );
        
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next()){
				forecast_id=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return forecast_id;
	}
	
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */ 
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source == wareHouseField){

			ListItem listItemwareHouse = wareHouseField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			m_M_Warehouse_ID=0;

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				m_M_Warehouse_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
	
		}	
		
		if (source == yearField){

			ListItem listItemwareHouse = yearField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			C_Year_ID=0;
			periodField.removeAllItems();

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				C_Year_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			
			KeyNamePair[] periodFieldKeyNamePair = getPeriod();

			for (int i = 0; i < periodFieldKeyNamePair.length; i++)
			{
				periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);			
			}
		}
		if (source == periodField){

			ListItem listItemwareHouse = periodField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			C_Period_ID=0;
			M_Forecast_ID=0;
			
			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				C_Period_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			 addOrder();
			 orderList.clear();
			 M_Forecast_ID=getForecast();
			 orderList=getOrderList();
			 for(int i=0;i<orderList.size();i++){
					Vector orderLine=(Vector)orderList.get(i);
					addOrderLine(orderLine, i+1);
			 }
		}
		
		if (source == forecastTypeField){

			ListItem listItemwareHouse = forecastTypeField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			forecast_type=0;

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				forecast_type=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}	
		}

		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		if(source == clearbtn) {
			
			try {
				FDialog.ask(m_WindowNo, form, "Do you want to clear data ?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								for(int i=0;i<orderList.size();i++){

									Vector line=(Vector)orderList.get(i);

									WDateEditor promisedatef = (WDateEditor) m_PromiseDateList.get(i);
									promisedatef.setValue(null);
									
									WDateEditor productionDatef = (WDateEditor) m_ProductionDateList.get(i);
									productionDatef.setValue(null);
									
									WNumberEditor qtyField = ((WNumberEditor)m_qtyList.get(i));
									qtyField.setValue(null);

									
								}
							}else {
								
							}
					}
				});
			} catch (Exception e6) {
				// TODO: handle exception
			}
			
			
		}
		
		if (source instanceof Label)
		{
			for(int i=0;i<orderList.size();i++)
			{
				Vector line=(Vector)orderList.get(i);
				
				int prod_id=(Integer)line.get(0);
				BigDecimal batchSize=(BigDecimal)line.get(1);
				batchSize= product_batchSize (prod_id);				
				Label ordrLabel=(Label)moveLineLabelList.get(i);
				
				BigDecimal qty =Env.ZERO;
				try
				{
					qty = (BigDecimal) ((WNumberEditor)m_qtyList.get(i)).getValue();
				}
				catch(Exception e111)
				{
					qty =Env.ZERO;
				}
				
				if (source == ordrLabel) {
					if (prod_id > 0) {

						WComponentsOfBOM ss = new WComponentsOfBOM(m_WindowNo, prod_id, batchSize,qty, AD_Org_ID, m_M_Warehouse_ID);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

							@Override
							public void onEvent(Event event) throws Exception {

							}
						});
					}
				}
				
				
			}
		}
				
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			forecast_isCheck();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}

	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	
	private void forecast_isCheck(){
		try{
						
			if(AD_Org_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				return;
			}
			
			if(C_Year_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Year.");
				return;
			}
			
			if(C_Period_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Period.");
				return;
			}
			
			if(forecast_type == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Forecast Type.");
				return;
			}
			
			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Date Promise .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Date Promise is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return ;
			}
			
			boolean is_selected=false;

			MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
			MWarehouse wh=new MWarehouse(Env.getCtx(),m_M_Warehouse_ID,null);
			MYear year=new MYear(Env.getCtx(),C_Year_ID,null);
			String type="";
			
			if(forecast_type == 1) type="Sales";
			if(forecast_type == 2) type="Purchase";
			if(forecast_type == 3) type="Manufacturing";

			String givenMovementList_msg="<b><font size=1> Confirm Forecast </font></b>";
			givenMovementList_msg=givenMovementList_msg+"<br>" +
					"<table border='1'>" +
						"<tr BGCOLOR='#C0C0C0'>" +
						"<td><font size=1>Org</font></td>"+
						"<td><font size=1>"+org.getName()+"</font></td>"+					
						"<td><font size=1>Warehouse</font></td>"+
						"<td colspan='3'><font size=1>"+wh.getName()+"</font></td></tr>" +
						"<tr BGCOLOR='#C0C0C0'><td><font size=1>Year</font></td>"+
						"<td><font size=1>"+year.getFiscalYear()+"</font></td>" +
						"<td><font size=1>Type</font></td>"+
						"<td><font size=1>"+type+"</font></td>" +
						"<td><font size=1>Date</font></td>"+
						"<td><font size=1>"+DateAcct+"</font></td>" +
						"</tr>" ;
			givenMovementList_msg=givenMovementList_msg+		
					"<tr BGCOLOR='#339999'>" +
					"<td ><font size=1>Product Code</font></td>" +
					"<td ><font size=1>Product Name</font></td>" +
					"<td ><font size=1>UOM</font></td>" +
					"<td ><font size=1>Safty Stock</font></td>" +
					"<td  ><font size=1>Batch Size</font></td>" +
					"<td ><font size=1>Qty</font></td></tr>" ;
			
			BigDecimal grandTotal=Env.ZERO;

			for(int i=0;i<orderList.size();i++){
			
				is_selected=true;
				Vector line=(Vector)orderList.get(i);

				int prod_id=(Integer)line.get(0);
				BigDecimal batchSize=(BigDecimal)line.get(1);
				batchSize= product_batchSize (prod_id);
				MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
		        MUOM uom=new MUOM(Env.getCtx(),mp.getC_UOM_ID(),null);

				BigDecimal qty =Env.ZERO;
				try
				{
					qty = (BigDecimal) ((WNumberEditor)m_qtyList.get(i)).getValue();
				}
				catch(Exception e111)
				{
					//System.out.println("Exception:"+e111.getMessage());
					String msg="Give correct Entry for <font color=blue> "+mp.getValue() +" - " + mp.getName()+"</font>";
					FDialog.error(m_WindowNo, form, "Error", msg);
					return;
				}
				
				if(qty == null  )
					continue;
				
				if( qty.compareTo(Env.ZERO)< 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Qty can not be less than to zero for product : "+mp.getValue() +" - " + mp.getName());
					return;
				}
				
				WDateEditor promisedatef = (WDateEditor) m_PromiseDateList.get(i);
				Timestamp promiseDate = (Timestamp)promisedatef.getValue();
				
				WDateEditor productionDatef = (WDateEditor) m_ProductionDateList.get(i);
				Timestamp productionDate = (Timestamp)productionDatef.getValue();

				if(promiseDate == null)
				{
					FDialog.error(m_WindowNo, form, "Error", "Select Promise Date for product : "+mp.getValue() +" - " + mp.getName());
					return;
					
				}
				if(productionDate == null)
				{
					FDialog.error(m_WindowNo, form, "Error", "Select Production Date for product : "+mp.getValue() +" - " + mp.getName());
					return;
					
				}
				
				if(qty.compareTo(Env.ZERO)> 0){
					givenMovementList_msg=givenMovementList_msg+		
							"<tr BGCOLOR='#87AFC7'>" +
							"<td ><font size=1>"+mp.getValue()+"</font></td>" +
							"<td ><font size=1>"+ mp.getName()+"</font></td>" +
							"<td ><font size=1>"+uom.getUOMSymbol()+"</font></td>" +
							"<td ><font size=1>"+getUnitsPerPallet(mp.get_ID())+"</font></td>" +
							"<td  ><font size=1>"+batchSize+"</font></td>" +
							"<td ><font size=1>"+qty+"</font></td></tr>" ;
				}					
							
			}
			
			if(!is_selected){
				FDialog.error(m_WindowNo, form, "FillMandatory", "No Line is selected.");
				return;
			}				
			
			givenMovementList_msg=givenMovementList_msg+"</table><table>";
			
			
			try {
				FDialog.ask(m_WindowNo, form,"", ""+givenMovementList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									forecast_Save();
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
							else{
								return;
							}
					}
				});
			} 
			catch (Exception e) {
				//isEntered = false;// 29 July 09
			}					
		}
		
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
	}

	private void forecast_Save()
	{
		try
		{
			if(AD_Org_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				return;
			}
			
			if(C_Year_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Year.");
				return;
			}
			if(C_Period_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Period.");
				return;
			}
			if(forecast_type == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Forecast Type.");
				return;
			}
			
			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Date Promise .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Date Promise is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return ;
			}
			
			boolean is_selected=false;

			MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
			MWarehouse wh=new MWarehouse(Env.getCtx(),m_M_Warehouse_ID,null);
			MYear year=new MYear(Env.getCtx(),C_Year_ID,null);
			String type="";
			
			if(forecast_type == 1) type="Sales";
			if(forecast_type == 2) type="Purchase";
			if(forecast_type == 3) type="Manufacturing";
			
			BigDecimal grandTotal=Env.ZERO;

			for(int i=0;i<orderList.size();i++){

				Vector line=(Vector)orderList.get(i);

				int prod_id=(Integer)line.get(0);

				MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
				
				BigDecimal qty =Env.ZERO;
				try
				{
					qty = (BigDecimal) ((WNumberEditor)m_qtyList.get(i)).getValue();
				}
				catch(Exception e111)
				{
					//System.out.println("Exception:"+e111.getMessage());
					String msg="Give correct Entry for <font color=blue> "+mp.getValue() +" - " + mp.getName()+"</font>";
					FDialog.error(m_WindowNo, form, "Error", msg);
					return;
				}
				
				if(qty == null  )
					continue;
				
				if(qty.compareTo(Env.ZERO)<0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Qty can not be less than or equal to zero for product : "+mp.getValue() +" - " + mp.getName());
					return;
				}	
				if(qty.compareTo(Env.ZERO)>0){
					is_selected=true;
				}
			}
			
			if(!is_selected){
				FDialog.error(m_WindowNo, form, "FillMandatory", "No Line is selected.");
				return;
			}				
						
  			try
  			{
				//Savepoint sp1=null;
				Boolean isCommit=true;
				Boolean isForecastCreated=false;
				int m_Forecast_ID=0;
				
				info="";
				/*
		      	trx=null;
		      	trx = Trx.get(Trx.createTrxName(trxName), true);
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1");
		      	set_TrxName(trx.getTrxName());
		      	*/
				
				trx = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);		      	
		      	trx.start();
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
					return;
				}
		      	
				if(trx.isActive())
				{
					MPeriod period=new MPeriod(Env.getCtx(),C_Period_ID,get_TrxName());
					MYear yr=new MYear(Env.getCtx(),C_Year_ID,null);
					String forecastType="";
					
					if(forecast_type == 1) forecastType="S";
					if(forecast_type == 2) forecastType="P";
					if(forecast_type == 3) forecastType="M";

					for(int i=0;i<orderList.size();i++){

						Vector line=(Vector)orderList.get(i);

						int prod_id=(Integer)line.get(0);
						MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
						int forecastLine_id=(Integer)line.get(2);
						
						WDateEditor promisedatef = (WDateEditor) m_PromiseDateList.get(i);
						Timestamp promiseDate = (Timestamp)promisedatef.getValue();
						
						WDateEditor productionDatef = (WDateEditor) m_ProductionDateList.get(i);
						Timestamp productionDate = (Timestamp)productionDatef.getValue();

						BigDecimal qty =Env.ZERO;
						try
						{
							qty = (BigDecimal) ((WNumberEditor)m_qtyList.get(i)).getValue();
						}
						catch(Exception e111)
						{
							//System.out.println("Exception:"+e111.getMessage());
							qty =Env.ZERO;
						}
						
						if(qty == null  )
							continue;
						
						if(!isForecastCreated && qty.compareTo(Env.ZERO) > 0){
							MForecast fs=new MForecast(Env.getCtx(),M_Forecast_ID,get_TrxName());
							
							fs.setAD_Org_ID(AD_Org_ID);
							fs.setC_Year_ID(C_Year_ID);
							fs.setC_Calendar_ID(year.getC_Calendar_ID());
							fs.setName(type+" Forecast of "+period.getName());
							//fs.setM_PriceList_ID(1000001);
							///fs.setforecast_type("M");
							//fs.setType(forecastType);
							fs.set_ValueOfColumn("Type", forecastType);
							
							if(fs.save()){
								isForecastCreated=true;
								m_Forecast_ID=fs.getM_Forecast_ID();
								info=info+" Saved Successfully. Forecast : "+fs.getName()+" . ID : "+m_Forecast_ID;

							}
							else{
								info=info+" Forecast not saved.";
								isCommit=false;
							}
						}
						if(isForecastCreated && qty.compareTo(Env.ZERO) > 0){
							MForecastLine fsl=new MForecastLine(Env.getCtx(),forecastLine_id,get_TrxName());
							fsl.setM_Forecast_ID(m_Forecast_ID);
							fsl.setM_Product_ID(prod_id);
							fsl.setC_Period_ID(C_Period_ID);
							fsl.setQty(qty);
							fsl.setSalesRep_ID(1000002);
							fsl.setM_Warehouse_ID(m_M_Warehouse_ID);
							//fsl.setDatePromised(period.getEndDate());
							if(promiseDate != null)
								fsl.setDatePromised( promiseDate);
							if(productionDate != null)
								fsl.set_ValueOfColumn("DateReceived",productionDate) ; // setDateReceived(productionDate);
							
							if(!fsl.save()){
								info=info+" Forecast Line not saved. Prod : "+mp.getValue()+" - "+mp.getName();
								isCommit=false;
							}								
						}						
					}
				}
				if(isCommit == true ){
					//trx.getConnection().commit();		
					trx.commit();
					FDialog.info(m_WindowNo, form, info);
					SessionManager.getAppDesktop().closeActiveWindow();
				}
			else
			{
				try
				{
					//trx.getConnection().rollback(sp1);
					trx.rollback();
					FDialog.info(m_WindowNo, form, "Rolled Back. "+info);
				}
				catch(Exception e1)
				{
					//System.out.println("Excep111"+e1.getMessage());
				}
			}
		}//=========End try
		catch (Exception e1) 
		{
			//if (sp1 != null) 
			{
				try {
					//trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e) {
					//System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.error(m_WindowNo, "Document Not Save. <br>"+info);
				//retMsg = retMsg+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				// return;
			}
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
		   }
		    
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Shipment and Invoice not saved.Please try Again.");
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
		   }		
	}
	
	
	private void cmd_selection (Object source)
	{

		/*for(int i=0;i<m_selectionList.size();i++){
			if (source == m_selectionList.get(i))
			{
				boolean select=isSelectionSelected(m_selectionList.get(i));
				Textbox tb=(Textbox)m_qtyList.get(i);
				tb.setEnabled(select);
			}
			
		}*/
	}	

	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	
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
	}
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();		

		
	}   //  vetoableChange
	
		

	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	  /*
	 * @date 17 June 09
	 */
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
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	@Override
	public ADForm getForm() {
		// TODO Auto-generated method stub
		return form;
	}
	
}

