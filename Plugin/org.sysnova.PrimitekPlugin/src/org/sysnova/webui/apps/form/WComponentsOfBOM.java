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
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MCharge;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.process.ProcessInfo;
///import org.compiere.report.ReportStarter;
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
import org.adempiere.exceptions.DBException;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;
/*
 * Author: Ayesha
 */
public class WComponentsOfBOM extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WComponentsOfBOM.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WBillPaymentAndAllocation";
		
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

	//=====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;
	
	
	private Label soLabel = new Label("Product");
	private Label soField = new Label();
	
	private Label grandTotalLabel = new Label("Grand Total");
	private Label grandTotalField = new Label();
	
	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	
	private Label soDateLabel = new Label("Invoice Date");
	private WDateEditor soDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;
	
	
	int C_Bank_Account_ID=0;
	int C_Activity_ID=0;
	int AD_TrxOrg_ID=0;
	//int C_Invoice_ID=0;
	int C_Charge_ID=0;
	int AD_Org_ID=0;
	int C_BPartner_ID=0;
	BigDecimal actualPayAmt=Env.ZERO;
	
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.00");
	
	HashMap hm=new HashMap();
	//int C_Order_ID=0;
	private int	m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	
	//==================================
	private ArrayList shipQtyList = new ArrayList();
	
	//int C_Invoice_ID=0;
	
	int M_Product_ID = 0;
	BigDecimal m_batchSize =Env.ZERO;
	BigDecimal m_forecastQty =Env.ZERO;
	
	private Label batchSizeLabel = new Label("Batch Size");
	private Label batchSizeField = new Label();
	
	private Label fqtyLabel = new Label("Forecast Qty");
	private Label fqtyField = new Label();
	
	private int m_AD_Org_ID = 0;
	private int m_M_Warehouse_ID = 0;

	/////////////////////////////////////////////////////////////
	private ArrayList moveLineLabelList = new ArrayList();
	private ArrayList billInv_List = new ArrayList();
	/////////////////////////////////////////////////////////////
	private Label wareHouseLabel = new Label();
	//private Listbox wareHouseField = new Listbox();
	private WTableDirEditor wareHouseField = null;
	int wh_ID =0;
	
	private ArrayList avalQtyList = new ArrayList();
	private ArrayList reqQtyList = new ArrayList();
	//end

	public WComponentsOfBOM(int window_no,int prod_id,BigDecimal batchSize, BigDecimal forecastQty ,int AD_Org_ID, int  M_Warehouse_ID)
	{
		m_WindowNo=window_no;
		M_Product_ID = prod_id;
		m_batchSize = batchSize;
		m_forecastQty = forecastQty;		
		m_AD_Org_ID = AD_Org_ID;
		m_M_Warehouse_ID = M_Warehouse_ID;
		
		initForm();
		this.setHeight("80%");
		this.setWidth("90%");

		AEnv.showWindow(this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 billInv_List=getOrderLine();
			 for(int i=0;i<billInv_List.size();i++){
				 Vector productLine =(Vector)billInv_List.get(i);
				 addOrderLineDetail(i+1,productLine);
			 }
			
			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getOrderLine(){
		ArrayList data1=new ArrayList();

		String sql = "  select ppb.line ,mp.value , mp.name,ppb.m_product_id, ppb.qtybom   \n"
				+ " from pp_product_bomline ppb \n"
				+ " join pp_product_bom ppb2 on (ppb.pp_product_bom_id = ppb2.pp_product_bom_id )\n"
				+ " join m_product mp on(mp.m_product_id = ppb.m_product_id)\n"
				+ " where   ppb2.m_product_id = "+M_Product_ID+"\n"
				+ " order by ppb.line ";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, null);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                
            	Vector line = new Vector();
            	line.add(rs.getInt(1));
            	line.add(rs.getString(2));
            	line.add(rs.getString(3));
            	line.add(rs.getInt(4));
            	line.add(rs.getBigDecimal(5));
            	data1.add(line);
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
		
		return data1;
	}
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();

		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

		AD_Column_ID = 1151; //M_Warehouse_ID;
		String ValidationCode  = " M_Warehouse.isActive = 'Y' and AD_Org_ID = "+m_AD_Org_ID +" " ;
		MLookup pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID ,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Warehouse_ID", 200194 ,
				false, ValidationCode);
		wareHouseField= new WTableDirEditor("M_Warehouse_ID", true, false, true, pp);
		wareHouseField.addValueChangeListener(this);
		//wareHouseField.getComponent().addEventListener(Events.ON_CHANGING, this); 
		wareHouseField.getComponent().setAutocomplete(false);
		wareHouseField.getComponent().setIconSclass("z-icon-search");
					
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09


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
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		soLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(soLabel,1);
		row1.appendCellChild(soField,2);
		MProduct mp=new MProduct(Env.getCtx(), M_Product_ID ,null);
		soField.setValue(mp.getValue()+"_"+mp.getName());		

		if(m_batchSize == null)
			m_batchSize = Env.ZERO;
		m_batchSize = m_batchSize.setScale(2, BigDecimal.ROUND_FLOOR);
		batchSizeLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(batchSizeLabel,1);
		row1.appendCellChild(batchSizeField ,2);
		batchSizeField.setValue(""+m_batchSize);	
		
		if(m_forecastQty == null)
			m_forecastQty = Env.ZERO;
		m_forecastQty = m_forecastQty.setScale(2, BigDecimal.ROUND_FLOOR);
		fqtyLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(fqtyLabel,1);
		row1.appendCellChild(fqtyField,2);
		fqtyField.setValue(""+m_forecastQty);	
		
		//M_Warehouse_ID
		wareHouseLabel.setStyle("font-weight:bold");
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField.getComponent(),2);
		wareHouseLabel.setValue("Warehouse");
		/*
		
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+m_AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			
			if(wareHouseKeyNamePair[i].getKey() == m_M_Warehouse_ID) {
				//wareHouseField.setSelectedIndex(i);
				//wh_ID = m_M_Warehouse_ID ;
			}
		}
		wareHouseField.setWidth("200px");
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		*/
		ZKUpdateUtil.setWidth(wareHouseField.getComponent(), "100%");
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		
		avalQtyList.clear();
		reqQtyList.clear();
				
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Parent Product");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Components of the BOM Formula");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	public void addOrderLine(){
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
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		moveLineLabelList.clear();
		
		Caption title2 = new Caption("Components of the BOM Formula");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:99%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		t=new Label("Line No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
		
		t=new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Product Category");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Std Qty/UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Required Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Available Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);

		t=new Label("Difference");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		 

	}
	private void addOrderLineDetail (int sl,int C_InvoiceLine_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);		
		//m_selectionList.add(cb);
		//productColRow.appendChild(cb);
		
		Vector line=new Vector();
		
		MInvoiceLine ol=new MInvoiceLine(Env.getCtx(),C_InvoiceLine_ID,null);
		MProduct mp=new MProduct(Env.getCtx(),ol.getM_Product_ID(),null);
		MCharge charge= new MCharge(Env.getCtx(),ol.getC_Charge_ID(),null);
		
		String aa="";
		
        aa=String.valueOf(ol.getLine());
        Label lineLabel=new Label(aa);
        productColRow.appendCellChild(lineLabel,1);
        
        if(ol.getM_Product_ID() >0 ) {
	        aa=String.valueOf(mp.getValue()+"-"+mp.getName());
	        productColRow.appendCellChild(new Label(aa),2);
        }else {
        	aa="";
 	        productColRow.appendCellChild(new Label(aa),2);
        }
        
        if(ol.getC_Charge_ID() > 0 ) {
        	aa=String.valueOf(charge.getName());
	        productColRow.appendCellChild(new Label(aa),2);
        }else {
        	aa="";
 	        productColRow.appendCellChild(new Label(aa),2);
        }
        
        aa= "";
        if(ol.getDescription() != null && ol.getDescription().equals("null")) {
        	aa=String.valueOf(ol.getDescription());
        }
        productColRow.appendCellChild(new Label(aa),2);
        
        aa=""+ol.getQtyEntered().setScale(2, BigDecimal.ROUND_FLOOR);
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
        
        aa=""+df.format(ol.getPriceEntered().setScale(2, BigDecimal.ROUND_FLOOR));
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
     
        aa=""+df.format(ol.getPriceEntered().multiply(ol.getQtyEntered()).setScale(2, BigDecimal.ROUND_FLOOR));
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
                
	}	//	addDisplay
	
	private void addOrderLineDetail (int sl,Vector productLine)
	{
		
		int LineNo = (Integer) productLine.get(0);
		String productCode = ""+ productLine.get(1);
		String productName = ""+ productLine.get(2);
		int product_ID = (Integer) productLine.get(3);
		MProduct mp=new MProduct(Env.getCtx(),product_ID,null);
		BigDecimal qtyBom = (BigDecimal) productLine.get(4);
						
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		String aa="";
		
        aa= ""+LineNo;
        Label t=new Label(aa);
        productColRow.appendCellChild(t,1);
        
        aa= ""+productCode;
        t=new Label(aa);
        productColRow.appendCellChild(t,2);
        
        aa= ""+productName;
        t=new Label(aa);
        productColRow.appendCellChild(t,3);
                
		if(mp.isBOM()){			
			t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		}
		else {
		}
		
		t.addEventListener(Events.ON_CLICK, this);		
	    moveLineLabelList.add(t);
        
        aa= ""+mp.getC_UOM().getName();
        t=new Label(aa);
        productColRow.appendCellChild(t,1);
        
        aa= ""+mp.getM_Product_Category().getName();
        t=new Label(aa);
        productColRow.appendCellChild(t,2);
        
        aa= ""+qtyBom.setScale(5, BigDecimal.ROUND_FLOOR);
        t=new Label(aa);
        productColRow.appendCellChild(t.rightAlign(),2);
        
        BigDecimal qtyrequired  = qtyBom.multiply(m_forecastQty);
        aa= ""+qtyrequired.setScale(5, BigDecimal.ROUND_FLOOR);
        t=new Label(aa);
        productColRow.appendCellChild(t.rightAlign(),2);
        
        
        BigDecimal qtyAval = getavailableQty(product_ID, m_M_Warehouse_ID);
        aa= ""+qtyAval.setScale(5, BigDecimal.ROUND_FLOOR);
        t=new Label(aa);
        productColRow.appendCellChild(t.rightAlign(),2);
        
        avalQtyList.add(t);
        
        //BigDecimal qtyDiff = qtyrequired.subtract(qtyAval);
        BigDecimal qtyDiff = qtyAval.subtract(qtyrequired);
        aa= ""+qtyDiff.setScale(5, BigDecimal.ROUND_FLOOR);
        t=new Label(aa);
        productColRow.appendCellChild(t.rightAlign(),2);
        
        reqQtyList.add(t);
        
        if(qtyDiff.signum() == -1) {
        	t.setStyle("font-weight: bold;color:red");
        	t.setValue("("+qtyDiff.abs()+")" ) ;
        }
        else
        	t.setStyle("font-weight: bold;color:green");
        
               
	}	//	addDisplay
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	HashMap lineMap=new HashMap();
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		else if (source instanceof Label)
		{
			int loc= moveLineLabelList.indexOf(source);
			Vector productLine =(Vector)billInv_List.get(loc);
			
			int prod_id = (Integer) productLine.get(3);
			MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
			BigDecimal qtyBom = (BigDecimal) productLine.get(4);
			
			BigDecimal batchSize=Env.ZERO; //(BigDecimal)productLine.get(1);
			batchSize= product_batchSize (prod_id);		
			
			BigDecimal batchSizeQty = qtyBom.multiply(m_forecastQty);
			
			BigDecimal qty =Env.ZERO;
			try
			{
				qty =qtyBom; ///(BigDecimal) ((WNumberEditor)m_qtyList.get(i)).getValue();
			}
			catch(Exception e111)
			{
				qty =Env.ZERO;
			}
			
			if (prod_id > 0) {

				//WComponentsOfBOMSemi ss = new WComponentsOfBOMSemi(m_WindowNo, prod_id, batchSize,qty, m_AD_Org_ID, m_M_Warehouse_ID);
				WComponentsOfBOMSemi ss = new WComponentsOfBOMSemi(m_WindowNo, prod_id, batchSize,batchSizeQty, m_AD_Org_ID, m_M_Warehouse_ID);
				ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

					}
				});
			}
			
			
		}
		/*
		else if (source == wareHouseField)
		{
			wh_ID=0;
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;

			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				wh_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();				
			}
			
			 
			updateQty(wh_ID);
			//end
		}
		*/
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			dispose();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}


	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int c_Order_ID=0;
	String approved="";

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
	
    ArrayList dataList=new ArrayList();

	private void payment_isCheck(){
		BigDecimal totalQty=Env.ZERO;
		//MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);

		dataList.clear();
		//hm=prevlineMap;
        
		for (int i = 0; i < invList.size(); i++)
		{
			
		}

		//if(dataList != null && dataList.size() > 0)
		//	hm.put(C_Order_ID,dataList);
		
		dispose();
		
	}

	private BigDecimal getavailableQty(int m_pro_ID,int warehouse_ID){

		StringBuffer sql = new StringBuffer("");
		
		BigDecimal qty=Env.ZERO;
		
		String extq="";
		if(warehouse_ID > 0) {
			extq=extq+" AND ml.M_Warehouse_ID  ="+warehouse_ID+" ";
		}
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable "
				+ " FROM M_StorageOnhand s "
				+ " join M_Locator ml on (s.m_locator_id=ml.M_Locator_ID) " +
				" WHERE s.M_Product_ID =" +m_pro_ID 
				+extq+
				//" AND ml.M_Warehouse_ID = "+warehouse_ID+
				" and s.AD_Org_ID = " +m_AD_Org_ID+
				"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					qty=rs.getBigDecimal(1);
				
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;
	
	}
	private void cmd_selection (Object source)
	{
		
		//log.log(Level.SEVERE, "not found - " + source);
	}	//	cmd_selection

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
		Object source =e.getSource();
		
		if(name.equals("toBeShippedQty")){
			BigDecimal prevOxyQty=Env.ZERO;
			BigDecimal newOxyQty=Env.ZERO;
			BigDecimal OrderQty=Env.ZERO;
			BigDecimal newOrderQty=Env.ZERO;
			for (int i = 0; i < invList.size(); i++)
			{
				Vector line=(Vector)invList.get(i);
				int C_OrderLine_ID=(Integer)line.get(0);
				WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);	
				MOrderLine ol=new MOrderLine(Env.getCtx(),C_OrderLine_ID,null);
				
				if(toBeShippedQty==source && ol.getLine() < 9000000) {					
					newOrderQty = (BigDecimal)toBeShippedQty.getValue();
					//toBeShippedQty.setValue(value);
					//newOrderQty= new BigDecimal(value.toString());
					line.set(1,toBeShippedQty);
					invList.set(i, line);
					
					
					OrderQty = ol.getQtyOrdered();//(BigDecimal)shipQtyList.get(i);
					
					break;
				}
				
			}
			for (int i = 0; i < invList.size(); i++)
			{
				Vector line=(Vector)invList.get(i);
				int C_OrderLine_ID=(Integer)line.get(0);
				WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);	
				MOrderLine ol=new MOrderLine(Env.getCtx(),C_OrderLine_ID,null);
				MProduct mp=new MProduct(Env.getCtx(),ol.getM_Product_ID(),null);
				
				if( ol.getLine() >= 9000000) {
				//if( mp.getName().toLowerCase().equals("oxygen bag")) {
					prevOxyQty= ol.getQtyOrdered(); //(BigDecimal)toBeShippedQty.getValue();
					newOxyQty= (prevOxyQty.divide(OrderQty ,10, BigDecimal.ROUND_HALF_UP)).multiply(newOrderQty);
					newOxyQty=newOxyQty.setScale(0,BigDecimal.ROUND_UP);
					
					toBeShippedQty.setValue(newOxyQty);
					line.set(1,toBeShippedQty);
					invList.set(i, line);
					//break;
			/*	}
				else {
					prevOxyQty= ol.getQtyOrdered(); // (BigDecimal)toBeShippedQty.getValue();
					newOxyQty= (prevOxyQty.divide(OrderQty ,2, BigDecimal.ROUND_HALF_UP)).multiply(newOrderQty);
					newOxyQty=newOxyQty.setScale(0,BigDecimal.ROUND_UP);
					
					toBeShippedQty.setValue(newOxyQty);
					line.set(1,toBeShippedQty);
					invList.set(i, line);
					//break;
				}*/
				}
				
			}
		}
		
		if(((String)name).equals("M_Warehouse_ID"))
		{
			wh_ID=0;
			if(value !="")
			{	
				wh_ID=Integer.parseInt((""+value));
			}
			else
			{
				wh_ID=0;
			}
			
			/*
			 * update qty
			 */
			updateQty(wh_ID);
			//end
			
		}
		
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
			}
			else
			{
				AD_Org_ID=0;
			}
			
		}

		
		else if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();
			}		
		}
		
	}   //  vetoableChange
	
		
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	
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
	public ArrayList getList(){
		return dataList; //lineMap;
	}
	
	private BigDecimal getSalesQty(int c_Order_ID, int M_Product_ID, int line) {
		
		
		BigDecimal qty=Env.ZERO;
		
		String sql = "Select Coalesce (sum(ml.qtyentered),0) as remainqty " + 
				"		from T_SalesOrder m    " + 
				"		join T_SalesOrderLine ml on(ml.T_SalesOrder_ID= m.T_SalesOrder_ID)  " + 
				"		where  ml.line ="+line+" and ml.isactive ='Y' " + 
				"		and m.QuotationOrder_ID= "+c_Order_ID +" and ml.M_Product_ID="+M_Product_ID;  
		try {
			System.out.println("test2: "+get_TrxName());
			PreparedStatement pstmt = DB.prepareStatement(sql,get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				qty = rs.getBigDecimal(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}		
		return qty;			
	}
	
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
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY name";//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	
	private void updateQty(int wh_ID) {
		
		for(int i=0;i<billInv_List.size();i++){
			
			Vector productLine =(Vector)billInv_List.get(i);
			 
			int LineNo = (Integer) productLine.get(0);
			String productCode = ""+ productLine.get(1);
			String productName = ""+ productLine.get(2);
			int product_ID = (Integer) productLine.get(3);
			MProduct mp=new MProduct(Env.getCtx(),product_ID,null);
			BigDecimal qtyBom = (BigDecimal) productLine.get(4);
			
			BigDecimal qtyrequired  = qtyBom.multiply(m_forecastQty);

			Label t= ( Label) avalQtyList.get(i) ;
			
			BigDecimal qtyAval = getavailableQty(product_ID, wh_ID);
	        String aa= ""+qtyAval.setScale(5, BigDecimal.ROUND_FLOOR);
	        t.setValue(""+aa);
	        	        
	        t= ( Label) reqQtyList.get(i) ;
	        BigDecimal qtyDiff = qtyAval.subtract(qtyrequired);
	        aa= ""+qtyDiff.setScale(5, BigDecimal.ROUND_FLOOR);
	        t.setValue(""+aa);
	        
	        if(qtyDiff.signum() == -1) {
	        	t.setStyle("font-weight: bold;color:red");
	        	t.setValue("("+qtyDiff.abs()+")" ) ;
	        }
	        else
	        	t.setStyle("font-weight: bold;color:green");
		 }
		
	}
}
