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
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MUOM;
import org.sysnova.model.X_T_Requisition;
import org.sysnova.model.X_T_RequisitionLine;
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
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;

public class WMoveLineAttrList extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WMoveLineAttrList.class);
	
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
	
	
	private Label soLabel = new Label("Requisition No");
	private Label soField = new Label();
	
	private Label lineLabel = new Label("Line No");
	private Label lineField = new Label("");
	
	private Label prodLabel = new Label("Product");
	private Label prodField = new Label("");
	
	private Label uomLabel = new Label("UOM");
	private Label uomField = new Label("");
	
	private Label reqQtyLabel = new Label("Requisition Qty");
	private Label reqQtyField = new Label("");

	private Label reqQtyLabel1 = new Label("Delivered Qty");
	private Label reqQtyField1 = new Label("");
	
	int AD_Org_ID=0;

	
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
	int M_MovementLine_ID=0;
	int ad_warehouseFrom_id = 0;
	private int	m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	BigDecimal alreadyDeliveredQty=Env.ZERO;
	
	//==================================
	private ArrayList shipQtyList = new ArrayList();

	/////////////////////////////////////////////////////////////
	
	public WMoveLineAttrList()
	{
	}

	public WMoveLineAttrList(int window_no,int moveLine_ID,ArrayList lMap,int ad_warehouseFrom_id1)
	{
		m_WindowNo=window_no;
		M_MovementLine_ID=moveLine_ID;
		prevlineMap=lMap;
		ad_warehouseFrom_id=ad_warehouseFrom_id1;
		//invoiceList=invList;
		initForm();
		this.setHeight("60%");
		this.setWidth("80%");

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

			X_T_RequisitionLine mvl=new X_T_RequisitionLine (Env.getCtx(),M_MovementLine_ID,null);
			//alreadyDeliveredQty=Env.ZERO;
			alreadyDeliveredQty = mvl.getQtyDelivered();
			//alreadyDeliveredQty=getAlreadyDeliveredQty(mvl.getM_Product_ID(),mvl.getM_Requisition_ID());
				
			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 //MMovementLine mvl=new MMovementLine (Env.getCtx(),M_MovementLine_ID,null);


			 BigDecimal remqty=mvl.getMovementQty().subtract(alreadyDeliveredQty);
			 
			 ArrayList billInv_List=product_AttributeIns_ID();
			 for(int i=0;i<billInv_List.size();i++){
				 Vector line = (Vector) billInv_List.get(i);
				 int attribute_ID=(Integer)line.get(0);
				 BigDecimal avlQty=(BigDecimal)line.get(1);
				 BigDecimal movqty=Env.ZERO;
				 
				 if(remqty.compareTo(avlQty)==1){
					movqty= avlQty;
					remqty=remqty.subtract(avlQty);
				}
				else{
					movqty= remqty;
					remqty=remqty.subtract(movqty);

				}
				 addOrderLineDetail(i+1,attribute_ID,avlQty,movqty,(String)line.get(2),(Integer)line.get(3));

			 }
			
			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	
	
	private ArrayList product_AttributeIns_ID(){

		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		X_T_RequisitionLine mvl=new X_T_RequisitionLine (Env.getCtx(),M_MovementLine_ID,null);
		
		MProduct mp=new MProduct(Env.getCtx(),mvl.getM_Product_ID(),null);
		String cond="";
		/*if(true) {
			cond=" and s.M_AttributeSetInstance_ID > 0 ";
		}*/

		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_AttributeSetInstance_ID,coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable,l.value,l.M_Locator_ID  " +
				" FROM  M_StorageOnhand s "
				+ "JOIN M_Locator l ON (l.M_Locator_ID=s.M_Locator_ID and l.M_warehouse_id="+ad_warehouseFrom_id+") "
				+ " Left JOIN M_AttributeSetInstance att ON (s.M_AttributeSetInstance_ID=att.M_AttributeSetInstance_ID)" +
				"WHERE s.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +mvl.getM_Product_ID() +
				//" AND s.M_Locator_ID="+ad_warehouseFrom_id+
				" and s.qtyonhand > 0  "+cond
				+ " group by s.M_AttributeSetInstance_ID,l.value ,att.guaranteedate,l.M_Locator_ID order by att.guaranteedate"
				);


		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if(rs.getBigDecimal(2).compareTo(Env.ZERO)==1)
					{
						Vector<Object> line = new Vector<Object>();
						
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getString(3));
						line.add(rs.getInt(4));
						data.add(line);
					}
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	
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

		//MMovementLine mvl=new MMovementLine (Env.getCtx(),M_MovementLine_ID,null);
		X_T_RequisitionLine mvl=new X_T_RequisitionLine (Env.getCtx(),M_MovementLine_ID,null);
		X_T_Requisition mv=new X_T_Requisition (Env.getCtx(),mvl.getT_Requisition_ID(),null);

		//MMovement mv=new MMovement (Env.getCtx(),mvl.getM_Movement_ID(),null);
		MProduct mp=new MProduct (Env.getCtx(),mvl.getM_Product_ID(),null);
		MUOM mpu=new MUOM (Env.getCtx(),mp.getC_UOM_ID(),null);

		row1.appendCellChild(soLabel,2);
		row1.appendCellChild(soField,3);
		soField.setValue(mv.getDocumentNo());		

		//row1.appendCellChild(lineLabel,2);
		//row1.appendCellChild(lineField,1);
		//lineField.setValue(""+mvl.getLine());	
		//lineField.setValue("");	

		row1.appendCellChild(prodLabel,2);
		row1.appendCellChild(prodField,5);
		prodField.setValue(mp.getValue()+"-"+mp.getName());	
		
		row1.appendCellChild(uomLabel,1);
		row1.appendCellChild(uomField,2);
		uomField.setValue(mpu.getUOMSymbol());	

		row1.appendCellChild(reqQtyLabel,2);
		row1.appendCellChild(reqQtyField,2);
		reqQtyField.setValue(""+mvl.getMovementQty());	
				
		row1.appendCellChild(reqQtyLabel1,2);
		row1.appendCellChild(reqQtyField1,2);
		reqQtyField1.setValue(""+alreadyDeliveredQty);	
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	private BigDecimal getAlreadyDeliveredQty(int prod_id, int req_ID){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;
		
		MRequisition req=new MRequisition(Env.getCtx(),req_ID,null);

		sql.append( "select 	sum(mvl.movementQty)\n" + 
				"\n" + 
				"from 	M_Movement mv\n" + 
				"	Join M_MovementLine mvl on (mvl.M_Movement_ID = mv.M_Movement_ID)\n" + 
				"\n" + 
				"where 	mvl.isActive='Y' and mv.docstatus in ('CO','CL') and mv.poreference like '%Req : %' \n" + 
				"	and split_part(mv.poreference,'Req : ',2)='"+req_ID+"'\n" + 
				"	and M_Product_ID= "+prod_id
				//rifat +"   and mv.M_ProductionBatch_ID = "+req.getM_ProductionBatch_ID()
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
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Order");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Order Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:54%; width:97%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:75%; position:absolute; right:2%;overflow:auto");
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
		
		Caption title2 = new Caption("Order Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Locator");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Attribute Set Instance");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,5);
		
		t=new Label("Available Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Move Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);

	}
	private void addOrderLineDetail (int sl,int attributesetInstance_ID, BigDecimal avlQty,BigDecimal moveQty,String loc,int loc_ID)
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
		
		String aa="";
		
        aa=""+sl;
        Label lineLabel=new Label(aa);
        productColRow.appendCellChild(lineLabel,1);

        aa=""+loc;
        productColRow.appendCellChild(new Label(aa),1);
        
        if(attributesetInstance_ID <= 0){
			aa="";
		}
		else{
			MAttributeSetInstance ats=new MAttributeSetInstance(Env.getCtx(),attributesetInstance_ID,null);
			DateFormat df = new SimpleDateFormat("dd-MM-yyyy");
			aa=ats.getDescription();
			if(ats.getGuaranteeDate() != null)
				aa=aa+" / "+df.format(ats.getGuaranteeDate());			
		}
        //aa=String.valueOf(ats.getDescription());
        productColRow.appendCellChild(new Label(aa),5);

        
        aa=""+avlQty;
        productColRow.appendCellChild(new Label(aa),2);
        
		WNumberEditor toBeShippedQty = new WNumberEditor("toBeShippedQty", false, false, true, DisplayType.Quantity, "");
		//toBeShippedQty.setReadWrite(false);
		toBeShippedQty.setValue(moveQty);
		toBeShippedQty.addValueChangeListener(this);
        productColRow.appendCellChild(toBeShippedQty.getComponent(),2);

        for(int j=0;j<prevlineMap.size() ;j++){
			Vector line1=(Vector)prevlineMap.get(j);
			int orderLine_ID = (Integer)line1.get(0);
        	BigDecimal qty = (BigDecimal)line1.get(1);
        	if(orderLine_ID == attributesetInstance_ID)
        		toBeShippedQty.setValue(qty);
		}

		line.add(attributesetInstance_ID);
		line.add(toBeShippedQty);
		line.add(loc_ID);

		invList.add(line);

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
		
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			payment_isCheck();
			//dispose();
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

		dataList.clear();
		//hm=prevlineMap;
		//MMovementLine ol=new MMovementLine(Env.getCtx(),M_MovementLine_ID,null);
		X_T_RequisitionLine ol=new X_T_RequisitionLine (Env.getCtx(),M_MovementLine_ID,null);

        BigDecimal toBeShipQty=ol.getMovementQty().subtract(alreadyDeliveredQty);

		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			int attribute_ID=(Integer)line.get(0);			
			WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);
			BigDecimal qty=Env.ZERO;
			
			if(toBeShippedQty.getValue() != null)
				qty=(BigDecimal)toBeShippedQty.getValue();	
			
			MProduct mp=new MProduct(Env.getCtx(),ol.getM_Product_ID(),null);
	        BigDecimal avlQty=getavailableQty(ol.getM_Product_ID(),attribute_ID,ad_warehouseFrom_id);
	        if(qty.compareTo(toBeShipQty) > 0 ){
	        	//FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than move qty for line : "+(i+1));
				//return;
	        }
	        if(qty.compareTo(avlQty) > 0){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than available qty for line : "+(i+1));
				return;
	        }
	        totalQty=totalQty.add(qty);
	        //if(qty.compareTo(Env.ZERO) > 0)
	        {
	        	//if(hm.containsKey(C_Order_ID)){
	        		//ArrayList list1=(ArrayList)hm.get(C_Order_ID);
	        	if(prevlineMap != null && prevlineMap.size() > 0){
  					for(int j=0;j<prevlineMap.size() ;j++){  //&& (!mp.getName().toLowerCase().equals("oxygen bag")
  						Vector line1=(Vector)prevlineMap.get(j);
						int orderLine_ID = (Integer)line1.get(0);
			        	BigDecimal qty1 = (BigDecimal)line1.get(1);
			        	if(orderLine_ID == attribute_ID)
			        		line1.set(1,qty);
  					}
					
				}
	        	else{
		        	Vector line1=new Vector();
		        	line1.add(attribute_ID);
		        	line1.add(qty);
		        	line1.add(avlQty);
		        	line1.add((Integer)line.get(2));
		        	
		        	dataList.add(line1);
	        	}
	        }
	        	        
		}
		if(totalQty.compareTo(toBeShipQty) > 0){
        	//FDialog.error(m_WindowNo, this, "FillMandatory", "Total entered qty is greater than Requisition Qty.");
			//return;
        }
	

		//if(dataList != null && dataList.size() > 0)
		//	hm.put(C_Order_ID,dataList);
		
		dispose();
		
	}

	private BigDecimal getavailableQty(int m_pro_ID,int attribute_ID,int m_warehouseFrom_id){

		StringBuffer sql = new StringBuffer("");
		
		BigDecimal qty=Env.ZERO;
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable FROM M_StorageOnhand s "
				+ " JOIN M_Locator l ON (l.M_Locator_ID=s.M_Locator_ID)" +
				" WHERE s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id= "+m_warehouseFrom_id+
				" AND s.M_AttributeSetInstance_ID = "+attribute_ID+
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
}
