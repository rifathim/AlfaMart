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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;
import java.util.Date;

import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.sysnova.model.X_M_ProductionBatch;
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
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;

public class WProductionBatchAssignment extends CustomViewFormFactory implements IFormController, EventListener , ValueChangeListener 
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
	int AD_User_ID = 0;
	int AD_UserTo_ID = 0;
	Row LeaveColRow=null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel ReqListPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	Panel assignedEmpListPanel = new Panel();
	
	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow=null;
	
	private ArrayList m_selectionList = new ArrayList();
	ArrayList RequisitionLineListData = new ArrayList(); 
	ArrayList reqNoLabelList = new ArrayList(); 
	private ArrayList<Textbox>		batchNoList = new ArrayList<Textbox>();

	
	Date datefrom=null;
	Date dateto=null;
	private String info="";

	Trx trx = null;

	Label dateDocLabel=new Label("Document Date");
	private WDateEditor dateDocField = new WDateEditor("dateDoc", true, false, true,null);
	
	Label dateRequiredLabel=new Label("Date Required");
	private WDateEditor dateRequiredField =new WDateEditor("dateRequired", true, false, true,null);
	
	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");

	private Label assigntoLabel = new Label("Assign To");
	private WTableDirEditor assigntoField;

	private Label typeLabel = new Label("Type");
	private Listbox docTypeField =  new Listbox();
	int c_doctype_id = 0;
	
	private Label dateRangeLabel = new Label("Date Range");
	private Datebox dateFrom = new Datebox();
	private Datebox dateTo = new Datebox();
	
	
	 private Label loginUserLabel = new Label("User");
	 private WTableDirEditor loginUserField;
	 
	private int AD_Org_ID=0;
	int m_Warehouse_ID=0;
	int m_priceList_ID=0;

	private Label priorityLabel = new Label("Warehouse");
	private Listbox priorityField =  new Listbox();
	int priority_ID=0;
	
	DecimalFormat df = new DecimalFormat("#,###.00");
	private Button addProductbtn = new Button("Select Product");
	
	int record_ID=0;
	 
	private WTableDirEditor productSearch = null;
	
	private Label AmountLabel = new Label("Amount");
	private WNumberEditor AmountField = new WNumberEditor("Amount", false, false, true, DisplayType.Amount, "");
	Label dateRequiredLabel1=new Label("Date Required (Line)");
	private WDateEditor dateRequiredField1 =new WDateEditor("dateRequired1", true, false, true,null);
	
	
	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();
	
	ArrayList daterequiredList = new ArrayList();
	
	private ArrayList actualBatchSize = new ArrayList();
	private ArrayList stdBatchSize = new ArrayList();
	
	//===============
	private ArrayList m_assigndateList = new ArrayList();
	private ArrayList m_mfgdateList = new ArrayList();
	private ArrayList m_expdateList = new ArrayList();
	
	private Label MFGyearLabel = new Label("MFG Year"); 
	private Listbox MFGyearField=new Listbox();
	int mfg_year_ID=0;
	
	private Label ExpiryyearLabel = new Label("Expiry Year"); 
	private Listbox ExpiryyearField=new Listbox();
	int Expiry_year_ID=0;
	
	private Label MFGperiodLabel = new Label("MFG Period"); 
	private Listbox MFGperiodField=new Listbox();
	int MFG_Period_ID=0;
				
	private Label ExpiryperiodLabel = new Label("Expiry Period"); 
	private Listbox ExpiryperiodField=new Listbox();
	int  Expiry_Period_ID=0;
	
	Textbox batchno=new Textbox();
	WDateEditor assigndateField = new WDateEditor("assigndateField", true, false, true,null);
	//WDateEditor mfgdateField = new WDateEditor("mfgdateField", true, false, true,null);
	//WDateEditor expdateField = new WDateEditor("expdateField", true, false, true,null);
	private ArrayList planQtyList = new ArrayList();
	//end

	public WProductionBatchAssignment()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel ();
			createSelectionPanel();
			addReqList();
			getRequisitionLineData();
			for(int i= 0; i<RequisitionLineListData.size();i++) {
				ArrayList ln=(ArrayList)RequisitionLineListData.get(i);
				display_Line(ln, i+1);
			}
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
	}
	
	private void createMainPanel ()
	{
		grpSelectionPanel.setStyle("height:19%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;
		form.appendChild(grpSelectionPanel);
	
		Caption caption = new Caption("MFG Batch Assignment Detail");
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(true);
		grpSelectProd.setStyle("height:75%;overflow:auto;top:18%;position:absolute;width:100%");
		form.appendChild(grpSelectProd);
		
		confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("Production Batch Assignment");
		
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
		row1.appendCellChild(orgField.getComponent(),3);
		ZKUpdateUtil.setWidth(orgField.getComponent(),"100%");
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
	
		//Warehouse
	/*	row1.appendCellChild(priorityLabel,1);
		priorityLabel.setStyle("font-weight:bold");
		priorityField.setRows(1);
		priorityField.setMold("select");
		priorityField.setName("type");
		KeyNamePair[] warehouseKeyNamePair = getWarehouse(AD_Org_ID);
		priorityField.setRows(1);
		priorityField.setMold("select");
		ZKUpdateUtil.setWidth(priorityField, "100%");
		for (int i = 0; i < warehouseKeyNamePair.length; i++)
		{
			priorityField.appendItem(warehouseKeyNamePair[i].getName(), warehouseKeyNamePair[i]);
		}
		priorityField.setEnabled(true);
		priorityField.addActionListener(this);
		row1.appendCellChild(priorityField,2);
		*/
		//Date Range
		dateRangeLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateRangeLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(dateFrom);
		hbox.appendChild(dateTo);
		row1.appendCellChild(hbox, 3);
		dateFrom.addEventListener(Events.ON_CHANGE, this);
		dateTo.addEventListener(Events.ON_CHANGE, this);
		
		Label t=new Label("");
		row1.appendCellChild(t,4);
		
		row1 = rows.newRow();		
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		 t=new Label("Batch No");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);		
		row1.appendCellChild(batchno, 2);
		
		t=new Label("Assign Date");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);
		row1.appendCellChild(assigndateField.getComponent(), 2);
		
		t=new Label("MFG Date");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);
		
		MFGyearField.setRows(1);
		MFGyearField.setMold("select");
		MFGyearField.setName("type");
		KeyNamePair[] warehouseKeyNamePair = getYear();
		MFGyearField.setRows(1);
		MFGyearField.setMold("select");
		ZKUpdateUtil.setWidth(MFGyearField, "100%");
		for (int i = 0; i < warehouseKeyNamePair.length; i++)
		{
			MFGyearField.appendItem(warehouseKeyNamePair[i].getName(), warehouseKeyNamePair[i]);
		}
		MFGyearField.setEnabled(true);
		MFGyearField.addActionListener(this);
		row1.appendCellChild(MFGyearField, 1);
				
		MFGperiodField.setRows(1);
		MFGperiodField.setMold("select");
		MFGperiodField.setName("type");
		 warehouseKeyNamePair = getPeriod(0);
		MFGperiodField.setRows(1);
		MFGperiodField.setMold("select");
		ZKUpdateUtil.setWidth(MFGperiodField, "100%");
		for (int i = 0; i < warehouseKeyNamePair.length; i++)
		{
			MFGperiodField.appendItem(warehouseKeyNamePair[i].getName(), warehouseKeyNamePair[i]);
		}
		MFGperiodField.setEnabled(true);
		MFGperiodField.addActionListener(this);
		row1.appendCellChild(MFGperiodField, 1);
		
		
		t=new Label("Expiry Date");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);
	
		ExpiryyearField.setRows(1);
		ExpiryyearField.setMold("select");
		ExpiryyearField.setName("type");
		warehouseKeyNamePair = getYear();
		ExpiryyearField.setRows(1);
		ExpiryyearField.setMold("select");
		ZKUpdateUtil.setWidth(ExpiryyearField, "100%");
		for (int i = 0; i < warehouseKeyNamePair.length; i++)
		{
			ExpiryyearField.appendItem(warehouseKeyNamePair[i].getName(), warehouseKeyNamePair[i]);
		}
		ExpiryyearField.setEnabled(true);
		ExpiryyearField.addActionListener(this);
		row1.appendCellChild(ExpiryyearField, 1);
		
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
		ExpiryperiodField.setEnabled(true);
		ExpiryperiodField.addActionListener(this);
		row1.appendCellChild(ExpiryperiodField, 1);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value =="" || value==null )
			{	
				AD_Org_ID=0;
			}
			else
			{			
				AD_Org_ID=Integer.parseInt((""+value));
			}
			getFilteredData();
		}
		else if(((String)name).equals("AD_User_ID"))
		{
			if(value =="" || value==null )
			{	
				AD_User_ID=0;
			}
			else
			{			
				AD_User_ID=Integer.parseInt((""+value));
			}
			getFilteredData();
		}
		else if(((String)name).equals("AD_UserTo_ID"))
		{
			if(value =="" || value==null )
			{	
				AD_UserTo_ID=0;
			}
			else
			{			
				AD_UserTo_ID=Integer.parseInt((""+value));
			}
		}
	}

	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == priorityField)
		{
			priority_ID=0;
			ListItem listitemWareHouse = priorityField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				priority_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			getFilteredData();
		}
		else if (source == docTypeField)
		{
			c_doctype_id=0;
			ListItem listitemWareHouse = docTypeField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				c_doctype_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			getFilteredData();
			
		}
		else if (source == MFGyearField){

			ListItem listItemwareHouse = MFGyearField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			mfg_year_ID=0;
			MFGperiodField.removeAllItems();

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				mfg_year_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			 MFG_Period_ID=0;
			KeyNamePair[] periodFieldKeyNamePair = getPeriod(mfg_year_ID);

			for (int i = 0; i < periodFieldKeyNamePair.length; i++)
			{
				MFGperiodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);			
			}
		}
		else if (source == MFGperiodField){

			ListItem listItemwareHouse = MFGperiodField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			MFG_Period_ID=0;

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				MFG_Period_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if (source == ExpiryperiodField){

			ListItem listItemwareHouse = ExpiryperiodField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			Expiry_Period_ID=0;

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				Expiry_Period_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if (source == ExpiryyearField){

			ListItem listItemwareHouse = ExpiryyearField.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			Expiry_year_ID=0;
			ExpiryperiodField.removeAllItems();

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				Expiry_year_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			Expiry_Period_ID=0;
			KeyNamePair[] periodFieldKeyNamePair = getPeriod(Expiry_year_ID);

			for (int i = 0; i < periodFieldKeyNamePair.length; i++)
			{
				ExpiryperiodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);			
			}
		}
		else if (source == dateFrom) 
		{
			datefrom=dateFrom.getValue();
			getFilteredData();
		}
		else if (source == dateTo) 
		{
			if (dateTo.getValue() != null)
			{
				dateto=dateTo.getValue();
				getFilteredData();
			}
		}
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
		daterequiredList.clear();
		batchNoList.clear();
		actualBatchSize.clear();
		stdBatchSize.clear();
		
		m_assigndateList.clear();
		m_mfgdateList.clear();
		m_expdateList.clear();
		planQtyList.clear();
				
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("SL No.");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Plan Doc. No");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
				
		t=new Label("Product Code");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,4);
		
		t=new Label("SKU");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Product Category");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
						
		t=new Label("UOM");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Plan Quantity");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Docstatus");
		t.setStyle("font-weight:bold");
		//LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Standard Batch Size");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Actual Batch Size");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		/*
		t=new Label("Batch No");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Assign Date");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("MFG Date");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Expiry Date");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		*/
		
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
		
	   int M_Productionbatch_ID = (Integer) line.get(0);
	   String docno=(String) line.get(1);
	   BigDecimal qty=(BigDecimal) line.get(2);
	   String docstatus=(String) line.get(3);
	   String product=(String) line.get(4);
	   String pcat=(String) line.get(5);
	   String uom=(String) line.get(6);
	   String val=(String) line.get(7);
	   
	   int p_id = (Integer) line.get(8);
	   MProduct bprod = new MProduct(Env.getCtx(), p_id,null);
	   BigDecimal batchsz= product_batchSize (p_id,M_Productionbatch_ID);
	   
	   	Checkbox cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);		
		cb.setSelected(false);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		productRow.appendCellChild(new Label(""+ln),1);	
		
		productRow.appendCellChild(new Label(docno),2);
		productRow.appendCellChild(new Label(val),2);
		productRow.appendCellChild(new Label(product),4);
		if(bprod.getSKU() != null)
			productRow.appendCellChild(new Label(bprod.getSKU()),1);
		else
			productRow.appendCellChild(new Label(""),1);
		productRow.appendCellChild(new Label(pcat),2);
		productRow.appendCellChild(new Label(""+uom),1);
		productRow.appendCellChild(new Label(""+qty).rightAlign(),2);
		planQtyList.add(qty);
		//productRow.appendCellChild(new Label(""+docstatus),1);
		productRow.appendCellChild(new Label(""+batchsz.setScale(2,BigDecimal.ROUND_FLOOR)).rightAlign(),2);
		stdBatchSize.add(batchsz);
		
		WNumberEditor actualBatchSizeField = new WNumberEditor("actualBatchSizeField", false, false, true, DisplayType.Amount, "");
		productRow.appendCellChild(actualBatchSizeField.getComponent(),2);
		actualBatchSizeField.setReadWrite(false);
		actualBatchSize.add(actualBatchSizeField);
		ZKUpdateUtil.setWidth(actualBatchSizeField.getComponent(),"100%");

		/*
		batchno=new Textbox();
		//batchno.setStyle("width:100px");
		ZKUpdateUtil.setWidth(batchno,"100%");
		batchno.setEnabled(false);
		productRow.appendCellChild(batchno,2);
		batchNoList.add(batchno);
		
		WDateEditor assigndateField = new WDateEditor("assigndateField", true, false, true,null);
		productRow.appendCellChild(assigndateField.getComponent(),2);
		m_assigndateList.add(assigndateField);
		assigndateField.setReadWrite(false);
		
		
		WDateEditor mfgdateField = new WDateEditor("mfgdateField", true, false, true,null);
		productRow.appendCellChild(mfgdateField.getComponent(),2);
		m_mfgdateList.add(mfgdateField);
		mfgdateField.setReadWrite(false);
		
		WDateEditor expdateField = new WDateEditor("expdateField", true, false, true,null);
		productRow.appendCellChild(expdateField.getComponent(),2);
		m_expdateList.add(expdateField);
		expdateField.setReadWrite(false);
		*/		
	}

	/**
	 * 	Get Array of getWarehouse
	 *	@return getWarehouse
	 */
	private KeyNamePair[] getWarehouse(int org_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					" WHERE  isActive='Y' "
					+ " and AD_Client_ID="+AD_Client_ID
					+ " and AD_Org_ID="+org_id
					+" ORDER BY name";
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWarehouse

	private void isCheck()
	{
		if(RequisitionLineListData != null && RequisitionLineListData.size() > 0){
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		
		String batchNo = ""+batchno.getValue();
		
		if(batchNo != null && !batchNo.isEmpty() && !batchNo.equals("null")) {
			
		}else {
			FDialog.error(m_WindowNo, form, "Error", "Batch No not found.");
			return;
		}
		
		Timestamp assignDate = (Timestamp) assigndateField.getValue();
		if(assignDate == null) {
			FDialog.error(m_WindowNo, form, "Error", "Assign Date not found.");
			return;
		}
		
		if(mfg_year_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "MFG year not found.");
			return;
		}
		if(MFG_Period_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "MFG period not found.");
			return;
		}
				
		if(Expiry_year_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Expiry year not found.");
			return;
		}
		if(Expiry_Period_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Expiry period not found.");
			return;
		}
		
	
		for (int i = 0; i < m_selectionList.size(); i++) 
  		{
			if (!isSelectionSelected(m_selectionList.get(i))) {
				continue;
			}	
			ArrayList ln =(ArrayList) RequisitionLineListData.get(i);
			
			/*
			WDateEditor assigndateField = (WDateEditor)m_assigndateList.get(i);
			
			if(assigndateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "Assign date not found.");
				return;
			}
			
			
			Textbox batchno =(Textbox) batchNoList.get(i);
			String batno=(String)batchno.getValue();
			
			if(batno == null || batno.isEmpty() ) {
				FDialog.error(m_WindowNo, form, "Error", "Batch No not found.");
				return;
			}
			
			
			WDateEditor mfgdateField = (WDateEditor)m_mfgdateList.get(i);
			if(mfgdateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "MFG date not found.");
				return;
			}
			
			WDateEditor expdateField= (WDateEditor)m_expdateList.get(i);
			if(expdateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "Expiry date not found.");
				return;
			}
			*/
			
  		}
		
		
		
		try {
			FDialog.ask(m_WindowNo, form,"Want To Assign","", new Callback<Boolean>() {
				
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
		try
		{
			trx = Trx.get(Trx.createTrxName("WProductionBatchAssignForm"), true);
			System.out.println("WProductionBatchAssignForm.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
	      		if(m_selectionList != null && m_selectionList.size() > 0){
	      			
	      			String batno=(String)batchno.getValue();
	      			
	      		for (int i = 0; i < m_selectionList.size(); i++) 
	      		{
					if (!isSelectionSelected(m_selectionList.get(i))) {
						continue;
					}	
					ArrayList ln =(ArrayList) RequisitionLineListData.get(i);
					int M_Productionbatch_ID = (Integer) ln.get(0);
					
					WNumberEditor actualBatchSizef = (WNumberEditor)actualBatchSize.get(i);
					BigDecimal  actualSize = (BigDecimal) actualBatchSizef.getValue();
					BigDecimal  stdSize = (BigDecimal) stdBatchSize.get(i);
					
					/*
					Textbox batchno =(Textbox) batchNoList.get(i);
					String batno=(String)batchno.getValue();
					
					WDateEditor assigndateField = (WDateEditor)m_assigndateList.get(i);
					WDateEditor mfgdateField = (WDateEditor)m_mfgdateList.get(i);
					WDateEditor expdateField= (WDateEditor)m_expdateList.get(i);
					*/												
					
					X_M_ProductionBatch pb = new X_M_ProductionBatch(Env.getCtx(),M_Productionbatch_ID,trx.getTrxName());
					pb.setBatchDocumentNo(batno);
					pb.setActualBatchSize(actualSize);
					pb.setStdBatchSize(stdSize);
					//==========
					pb.setassignDate((Timestamp) assigndateField.getValue() );
					
					pb.setMFG_Period_ID(MFG_Period_ID);
					pb.setmfg_year_ID(mfg_year_ID);
					pb.setExpiry_Period_ID(Expiry_Period_ID);
					pb.setExpiry_year_ID(Expiry_year_ID);
										
				//	pb.setmfgDate((Timestamp) mfgdateField.getValue() );
				//	pb.setexpirydate((Timestamp) expdateField.getValue() );
					//=========
					
					boolean rqSave=pb.save();
  					
  					if(!rqSave){
  						info=info+" ProductionBatch Not Saved.";
  						IsCommit = false;
  					}
  					else{
  						String sql="update M_ProductionBatchLine "
  								+ "set batchdocumentno='"+batno+"' "
  								+ ", assignDate ='"+(Timestamp) assigndateField.getValue()+"' "
  								//+ ",mfgDate = '"+(Timestamp) mfgdateField.getValue() +"' "
  								//+ ",expirydate='"+(Timestamp) expdateField.getValue() +"' "
  								+ ",mfg_year_ID = "+mfg_year_ID +" "
  								+ ",Expiry_year_ID = "+Expiry_year_ID +" "
  								+ ",MFG_Period_ID = "+MFG_Period_ID +" "
  								+ ",Expiry_Period_ID = "+Expiry_Period_ID +" "
  								
  										+ " where M_ProductionBatch_id="+pb.get_ID()+"";
  						int no=DB.executeUpdate(sql,trx.getTrxName());
  						System.out.println("Updated:"+no);
  					}
 	      		}
		      	if (IsCommit == true)
				{
					trx.commit();
					clearheader();
					getFilteredData();
					info = "Assigned Successfully. Requisition No : "+reqNo;
					info=info+"<br>"
							+ "<font color=blue face=verdana>Make sure your printer is ready."
							+ "</font><br><font size=2 face=verdana></n>";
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
		}
	}
	
	private void clearheader() {
		
		batchno.setValue("");
		assigndateField.setValue(null);
		
		mfg_year_ID=0;
		MFGyearField.setValue(null);
		
		MFG_Period_ID=0;
		MFGperiodField.setValue(null);
		
		Expiry_year_ID=0;
		ExpiryyearField.setValue(null);
		
		Expiry_Period_ID=0;
		ExpiryperiodField.setValue(null);
		
	}

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++)
		{ 
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				
				WNumberEditor actualBatchSizef = (WNumberEditor)actualBatchSize.get(i);
				actualBatchSizef.setReadWrite(selected);
				
				BigDecimal planQty = (BigDecimal) planQtyList.get(i);
				actualBatchSizef.setValue(planQty);
				
				/*
				Textbox qty = (Textbox)batchNoList.get(i);
				qty.setEnabled(selected);
				
				WDateEditor assigndateField = (WDateEditor)m_assigndateList.get(i);
				assigndateField.setReadWrite(selected);
				
				WDateEditor mfgdateField = (WDateEditor)m_mfgdateList.get(i);
				mfgdateField.setReadWrite(selected);
				
				WDateEditor expdateField= (WDateEditor)m_expdateList.get(i);
				expdateField.setReadWrite(selected);
				*/
			}
		}
		
	}
		
	
	private void clearAll(){
			addReqList();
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
	}	//	isSelected
	

	
	private void getRequisitionLineData() 
	{
		String org_ext="";
		String daterange_ext="";
		String fdate=null,tdate=null;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		if(datefrom!=null)
		{
			fdate = dateFormat.format(datefrom);
		}
		if(dateto!=null)
		{
			tdate = dateFormat.format(dateto);
		}
	       
		if(AD_Org_ID>0) org_ext=" and ad_org_id="+AD_Org_ID+"";
		if(datefrom!=null && dateto!=null) daterange_ext=" and (movementdate between '"+fdate+"' and '"+tdate+"')";
		
		String sql=" SELECT M_ProductionBatch_id,documentno,targetqty,docstatus,\n"
				+ "(select  name from m_product where m_product_id=pb.m_product_id) as product,\n"
				+ "(select name from m_product_category where m_product_category_id =(select m_product_category_id from m_product where m_product_id=pb.m_product_id)) as pcat,\n"
				+ "(select name from c_uom where c_uom_id =(select c_uom_id from m_product where m_product_id=pb.m_product_id)) as uom\n"
				+ " ,(select value  from m_product where m_product_id=pb.m_product_id)"
				+ ",pb.m_product_id "
				+ "from M_ProductionBatch pb where AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())
				+" and isActive ='Y' and batchdocumentno is null\n"
				+ " and pb.docstatus ='CO' "
				+ " "+org_ext+" "+daterange_ext+" order by documentno";

		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
					int productionBatch_id=rs.getInt(1);
					String documentno=rs.getString(2);
					BigDecimal qty=rs.getBigDecimal(3);
					String docstatu=rs.getString(4);
					String product=rs.getString(5);
					String pcat=rs.getString(6);
					String uom=rs.getString(7);
					String val =rs.getString(8);
					int p_id =rs.getInt(9);
					
					ArrayList line = new ArrayList();
					line.add(productionBatch_id);
					line.add(documentno);
					line.add(qty);
					line.add(docstatu);
					line.add(product);
					line.add(pcat);
					line.add(uom);
					line.add(val);
					line.add(p_id);
					RequisitionLineListData.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
	}
	private void getFilteredData() 
	{
		RequisitionLineListData.clear();
		reqNoLabelList.clear();
		getRequisitionLineData();
		clearAll();
		for(int i= 0; i<RequisitionLineListData.size();i++) {
			ArrayList ln=(ArrayList)RequisitionLineListData.get(i);
			display_Line(ln, i+1);
		}
	}
	
	private BigDecimal product_batchSize(int prod_id, int plan_ID) {

		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		X_M_ProductionBatch pb = new X_M_ProductionBatch(Env.getCtx(),plan_ID,null);
		MLocator loc = new MLocator(Env.getCtx(), pb.getM_Locator_ID(),null);
		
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
	
	private KeyNamePair[] getPeriod(int C_Year_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Period_ID,name,periodno from C_Period "
				+ " where ad_client_id="+AD_Client_ID
				+" and C_Year_ID = "+C_Year_ID
				+ " order by periodno ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getYear()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Year_ID,fiscalyear from C_Year "
				+ " where ad_client_id="+AD_Client_ID
				+ " order by fiscalyear ";

		return DB.getKeyNamePairs(sql,true);
	}
	

}