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
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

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
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MLocation;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQLine;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.MRfQResponseLineQty;
import org.compiere.process.ProcessInfo;
import org.compiere.process.RfQResponseCComplete;
import org.compiere.process.RfQResponseRank;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.MRfQResponseLineExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WCreatePOFromRFQ extends CustomViewFormFactory implements IFormController, EventListener , ValueChangeListener 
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
	ArrayList RFQResponseListData = new ArrayList();
	ArrayList RFQResponseListData1 = new ArrayList(); 
	ArrayList BPLabelList = new ArrayList(); 
	private ArrayList m_completebtnList = new ArrayList();
	ArrayList winner_selection_List = new ArrayList();
	ArrayList responseLine_List = new ArrayList(); 
	
	Date datefrom=null;
	Date dateto=null;
	private String info="";
	Button completeBtn = null;
	String btnlabel="Complete";
	
	Button createPOBtn = null;
	String createPObtnlabel="Create PO";
	ArrayList createPObtnLabelList = new ArrayList(); 
	

	Trx trx = null;
	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");

	 private Label loginUserLabel = new Label("User");
	 private WTableDirEditor loginUserField;
	
	private int AD_Org_ID=0;
	private Label rfqLabel = new Label("RFQ");
	private Listbox rfqField =  new Listbox();
	int c_rfq_id=0;

	private Label rfqnameLabel = new Label("RFQ Name");
	private Label rfqnameField =  new Label();
	DecimalFormat df = new DecimalFormat("#,###.00");
	
	String processname="";
	
	//============by ayesha
	ArrayList recommendedwinner_selection_List = new ArrayList();
	ArrayList comments_List = new ArrayList();
	ArrayList responselinelist = new ArrayList();
	
	ArrayList responseList = new ArrayList(); 
	//end

	public WCreatePOFromRFQ()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel ();
			createSelectionPanel();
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
		grpSelectionPanel.setStyle("height:12%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;
		form.appendChild(grpSelectionPanel);
	
		Caption caption = new Caption("Response Line Detail");
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(true);
		grpSelectProd.setStyle("height:75%;overflow:auto;top:12%;position:absolute;width:100%");
		form.appendChild(grpSelectProd);
		
		confirmPanel.setStyle("height:10%;width:95%;top:93%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("RFQ Response Entry");
		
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
		orgField.setValue(AD_Org_ID);
		
		MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
		//RFQ
		row1.appendCellChild(rfqLabel,1);
		rfqLabel.setStyle("font-weight:bold");
		KeyNamePair[] rfqKeyNamePair = getRFQList();
		rfqField.setRows(1);
		rfqField.setMold("select");
		ZKUpdateUtil.setWidth(rfqField, "100%");
		for (int i = 0; i < rfqKeyNamePair.length; i++)
		{
			rfqField.appendItem(rfqKeyNamePair[i].getName(),rfqKeyNamePair[i]);
		}
		rfqField.setEnabled(true);
		rfqField.addActionListener(this);
		row1.appendCellChild(rfqField,2);
		
		//RFQ Name
		row1.appendCellChild(rfqnameLabel,1);
		rfqnameLabel.setStyle("font-weight:bold");
		row1.appendCellChild(rfqnameField,2);
		//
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
			
			c_rfq_id=0;
			rfqField.removeAllItems();
			KeyNamePair[] rfqKeyNamePair = getRFQList();
			ZKUpdateUtil.setWidth(rfqField, "100%");
			for (int i = 0; i < rfqKeyNamePair.length; i++)
			{
				rfqField.appendItem(rfqKeyNamePair[i].getName(),rfqKeyNamePair[i]);
			}
			//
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

	ArrayList selectedWinnerResponseline_list=new ArrayList();
	ArrayList selectedWinnerResponselineComments_list=new ArrayList(); // by ayesha
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == rfqField)
		{
			c_rfq_id=0;
			ListItem listitemRFQ = rfqField.getSelectedItem();
			KeyNamePair rfqFieldKeyNamePair = null;
			Object rfqFieldvalue=null;
			Object rfqFieldName=null;
			
			if (listitemRFQ != null)
			{
				rfqFieldKeyNamePair = (KeyNamePair)listitemRFQ.getValue();
				rfqFieldvalue= rfqFieldKeyNamePair.getKey();
				rfqFieldName= rfqFieldKeyNamePair.getName();
				c_rfq_id=Integer.valueOf( rfqFieldvalue+"").intValue();
				MRfQ rfq=new MRfQ(Env.getCtx(), c_rfq_id, null);
				rfqnameField.setValue((String)rfq.getName());
			}
			getFilteredData();
		}
	/*	else if (source instanceof Label)
		{
			for (int i = 0; i < RFQResponseListData.size(); i++) {
				int Response_ID = (Integer) RFQResponseListData.get(i);
				Label bpLabel = (Label) BPLabelList.get(i);
				///Label CreatePOLabel = (Label) createPObtnLabelList.get(i);
				if (source == bpLabel) {
					if (!isSelectionSelected(m_selectionList.get(i))) {
						FDialog.error(m_WindowNo, form, "FillMandatory", " Response Line Not Selected ");
						return;
					}
					if (Response_ID > 0) {
					WRFQResponseInfo reponseInfo = new WRFQResponseInfo(m_WindowNo, Response_ID);
					reponseInfo.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
						public void onEvent(Event event) throws Exception {
						}
					});
					}
				}
			}
		}*/
		else if (m_completebtnList.contains(source)) 
		{

			int loc = m_completebtnList.indexOf(source);
			int response_ID = (Integer) RFQResponseListData.get(loc);
			checkRFQReposePrice(response_ID);
		}
		else if (createPObtnLabelList.contains(source)) 
		{
			selectedWinnerResponseline_list.clear();
			selectedWinnerResponselineComments_list.clear();//by ayesha
			RFQResponseListData1.clear();
			int loc = createPObtnLabelList.indexOf(source);
			
			//ArrayList RFQResponseListData2=getRFQResponseData1();
			//int response_ID = (Integer) RFQResponseListData2.get(loc);
			
			
			int response_ID = (Integer)  responseList.get(loc);
			
			responseLine_List=getResponseLine(response_ID);
			
			for (int i=0;i<responseLine_List.size();i++)
			{
				int  responseline_id=(Integer)responseLine_List.get(i);

				Iterator iter = (Iterator) winnerMap.entrySet().iterator();
				while(iter.hasNext()) 
				{
					Map.Entry entry = (Map.Entry) iter.next();
					int key=(Integer)entry.getKey();
					Checkbox value=(Checkbox)entry.getValue();
					System.out.println(entry.getKey());
					
					
					if (isSelectionSelected(value)) 
					{
						if(responseline_id==key) {
							selectedWinnerResponseline_list.add(responseline_id);	
							
							for(int j=0; j<responselinelist.size(); j++) {
								int responseline_ID = (Integer) responselinelist.get(j);
								Textbox cmmntbox = (Textbox) comments_List.get(j);
								String cmnt =cmmntbox.getValue();
								
								if(responseline_id == responseline_ID) {
									if(cmnt != null && !cmnt.isEmpty() && !cmnt.isBlank()) {
										
									}else {
										FDialog.error(m_WindowNo, form, "FillMandatory", "Please provide comments Selected Winner");
										return;
									}
									selectedWinnerResponselineComments_list.add(cmnt);
								}
							}
						}
					}
				}
			}
			if(selectedWinnerResponseline_list.size()==0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", " Select Winner for this BP Before Create PO");
				return;
			}
			
			/*
			MRfQResponseLine resl=new MRfQResponseLine(ctx,responseline_id, null);
			int requisitionline_id=resl.getC_RfQLine().getM_RequisitionLine_ID();
			MRequisitionLine rl=new MRequisitionLine(ctx,requisitionline_id,null);
			*/
			
			/*
			///===========by ayesha
			MRfQResponse res=new MRfQResponse(Env.getCtx(),response_ID,null);
			if(res.getC_Order_ID() > 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", 
						" PO already created ");
				return;
				
			}
			*/
			
			
			
			
			//end
			
			
			if (response_ID > 0) 
			{
				WRfqToPOInfo reponseInfo = new WRfqToPOInfo(m_WindowNo, response_ID, selectedWinnerResponseline_list
						, selectedWinnerResponselineComments_list );
				reponseInfo.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
					public void onEvent(Event event) throws Exception {
						getFilteredData();
					}
				});
			}
		}
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			CheckAndRank(c_rfq_id);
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
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold");
		///LeaveColRow.appendCellChild(t,1);

		t=new Label("SL No.");
		///t.setStyle("font-weight:bold");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("BP Code");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
				
		t=new Label("Business Partner");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Address");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
						
		/*t=new Label("Complete Response Line");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		*/
		///t=new Label("BP Rank");
		///t.setStyle("font-weight:bold");
		///LeaveColRow.appendCellChild(t,1);
		
		t=new Label("PO Creation");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		
		t=new Label("Product Rank");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Price");
		t.setStyle("font-weight:bold;text-align:right");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Recommended Winner");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Select Winner");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Comments");
		t.setStyle("font-weight:bold;text-align:center");
		LeaveColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(ReqListPanel);
		ReqListPanel.setStyle("height:98%; width:100%; overflow:auto");
		ReqListPanel.appendChild(productLayout);
		ReqListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);
	}
	HashMap winnerMap=new HashMap();
	private void display_Line(int line, int ln)
	{
		int bpcnt=0;
		/*DecimalFormat df = new DecimalFormat("#,###.00");
		productRow = productRows.newRow();  
		if(ln%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		*/
	   int c_rfqresponse_id = (Integer) line;
	   
	   String sql="select resl.c_rfqresponseline_id,reslq.c_rfqresponselineqty_id"
			   			+ " , ( select 1\n"
			   			+ "  from  \n"
			   			+ " (\n"
			   			+ " select \n"
			   			+ " 	coalesce((select coalesce(sum(col.qtyordered),0) from c_orderline col where col.m_product_ID = rfqData.m_product_ID\n"
			   			+ " 		and  col.c_rfqresponse_id  = res.c_rfqresponse_id and col.line < 9000000 and col.isactive ='Y' ),0) orderQty\n"
			   			+ " 		,coalesce( max(finalQty),0) rfqQty  \n"
			   			+ " from \n"
			   			+ " (\n"
			   			+ " select  coalesce(acrlq.quotationqty,rfql.qty ) finalQty\n"
			   			+ " , (select crfql.m_product_ID from c_rfqline crfql where crfql.c_rfqline_id  = resl.c_rfqline_id fetch first row only  ) m_product_ID\n"
			   			+ " ,rfql.c_rfqline_id\n"
			   			+ "    from C_RfQLineQty rfql   \n"
			   			+ "    join c_rfqresponselineqty acrlq  on (acrlq.c_rfqresponseline_ID = resl.c_rfqresponseline_ID) \n"
			   			+ "   where  acrlq.c_rfqresponselineqty_ID = reslq.c_rfqresponselineqty_ID and rfql.C_RfQLine_ID = resl.C_RfQLine_ID    \n"
			   			+ "    ) rfqData\n"
			   			+ " group by rfqData.c_rfqline_id, rfqData.m_product_ID\n"
			   			+ " )rfqData1\n"
			   			+ " where coalesce(rfqqty,0) - coalesce(orderQty,0) > 0 fetch first row only  "						
								+ " ) "
	   		+ "   \n"
	   		+ "from c_rfqresponse res\n"
	   		+ "join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
	   		+ "join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
	   		+ "where res.c_rfqresponse_id="+c_rfqresponse_id+""
	   				//+ " and resl.IsSelectedWinnerRecommend ='Y' "
	   				+ "";
	   try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				
				int c_rfqresponseline_id=rs.getInt(1);
				int c_rfqresponselineqty_id=rs.getInt(2);
				
				   MRfQResponse rfqres=new MRfQResponse(Env.getCtx(),c_rfqresponse_id, null);
				   MBPartner bp = new MBPartner(Env.getCtx(),rfqres.getC_BPartner_ID(), null);
				   String bplSql = "select c_bpartner_location_id from c_bpartner_location where c_bpartner_id="+bp.getC_BPartner_ID()+"";
				   int bpl_loc_id=DB.getSQLValue(null,bplSql);
				   MBPartnerLocation bpl = new MBPartnerLocation(Env.getCtx(),bpl_loc_id,null);
				   MLocation loc = new MLocation(Env.getCtx(),bpl.getC_Location_ID(),null);
				   System.out.println(bpl.getName());
				   
				   MRfQResponseLineExt rfqresl=new MRfQResponseLineExt(Env.getCtx(),c_rfqresponseline_id, null);
				   MRfQResponseLineQty rfqreslq=new MRfQResponseLineQty(Env.getCtx(),c_rfqresponselineqty_id, null);
				   MRfQLine rfql=new MRfQLine(Env.getCtx(),rfqresl.getC_RfQLine_ID(), null);
				   MProduct prod = new MProduct(Env.getCtx(),rfql.getM_Product_ID(),null);
				
				
				DecimalFormat df = new DecimalFormat("#,###.00");
				//append
				productRow = productRows.newRow();  
				if(ln%2==0)
					productRow.setStyle("border-width:0.1px;background:#F0F8FF");
				else
					productRow.setStyle("border-width:0.1px;background: #F5F5F5");
				
			   	Checkbox cb = new Checkbox();
				if(bpcnt>0)
				cb.setVisible(false);
			   	cb.setEnabled(false);
				cb.addActionListener(this);		
				cb.setSelected(true);
		
				m_selectionList.add(cb);
			///	productRow.appendCellChild(cb,1);
				
				Label SLlabel=new Label(""+ln);
				SLlabel.setStyle("text-align:center");
				if(bpcnt>0) SLlabel.setVisible(false);
				productRow.appendCellChild(SLlabel,1);	
				
				///String bpcode=bp.getValue();
				Label bpcodelabel=new Label(bp.getValue());
				bpcodelabel.setStyle("text-align:center");
				if(bpcnt>0) bpcodelabel.setVisible(false);
				productRow.appendCellChild(bpcodelabel,1);
				///bpcodelabel.addEventListener(Events.ON_CLICK, this);
				///bpcodelabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:green");
				BPLabelList.add(bpcodelabel);
				
				Label bpnamelabel=new Label(bp.getName());
				if(bpcnt>0) bpnamelabel.setVisible(false);
				productRow.appendCellChild(bpnamelabel,2);
				
				Label addresslabel=new Label(bpl.getName());
				if(bpcnt>0) addresslabel.setVisible(false);
				productRow.appendCellChild(addresslabel,2);
									
				createPOBtn = new Button();
				if(bpcnt>0) createPOBtn.setVisible(false);
				createPOBtn.setLabel(createPObtnlabel);
				String tooltiptext1 = "Create Purchase Order";
				createPOBtn.setTooltiptext(tooltiptext1);
				createPOBtn.addEventListener(Events.ON_CLICK, this);
				createPOBtn.setStyle("height: 20px; width:100%; left:01px; color: green;font-weight:bold");
				if(rs.getInt(3) < 1 )
					createPOBtn.setEnabled(false);
				else
					createPOBtn.setEnabled(true);
				productRow.appendCellChild(createPOBtn, 1);
				createPObtnLabelList.add(createPOBtn);
				
				Label productcodelabel=new Label(""+prod.getValue());
				productcodelabel.setStyle("text-align:center");
				productRow.appendCellChild(productcodelabel,1);
				productRow.appendCellChild(new Label(prod.getName()),2);
				
				Label ranklabel=new Label(""+rfqreslq.getRanking());
				ranklabel.setStyle("text-align:center");
				productRow.appendCellChild(ranklabel,1);
				productRow.appendCellChild(new Label(""+df.format(rfqreslq.getPrice())).rightAlign(),1);
			   
				//==========by ayesha
				Checkbox cb_winner_recom = new Checkbox();
				cb_winner_recom.setStyle("padding-left:40px");
				cb_winner_recom.setEnabled(false);
				//cb_winner_recom.addActionListener(this);
				if(rfqresl.isSelectedWinnerRecommend())
					cb_winner_recom.setSelected(true);
				recommendedwinner_selection_List.add(cb_winner_recom);
				productRow.appendCellChild(cb_winner_recom,1);
				//end
				
				Checkbox cb_winner = new Checkbox();
				cb_winner.setStyle("padding-left:40px");
				if(rfqres.getC_Order_ID() >0)
					cb_winner.setEnabled(false);
				else
					cb_winner.setEnabled(true);
			   	cb_winner.addActionListener(this);		
			   	cb_winner.setSelected(false);
			   	if(rfqresl.isSelectedWinner())
			   		cb_winner.setSelected(true);
			   	winner_selection_List.add(cb_winner);
				productRow.appendCellChild(cb_winner,1);
				
				//==========by ayesha
				Textbox commnetsField = new Textbox();
				commnetsField.setMultiline(true);
				productRow.appendCellChild(commnetsField,1);
				comments_List.add(commnetsField);
				if(rfqresl.getHelp() != null)
					commnetsField.setValue(""+rfqresl.getHelp());
				responselinelist.add(rfqresl.get_ID());
				ZKUpdateUtil.setWidth(commnetsField, "100%");
				if(rfqres.getC_Order_ID() >0)
					commnetsField.setEnabled(false);
				else
					commnetsField.setEnabled(true);
				//end
				
				///responseLine_List.add(c_rfqresponseline_id);
				winnerMap.put(c_rfqresponseline_id, cb_winner);
				
				responseList.add(c_rfqresponse_id);
				
			//	System.out.println("c_rfqresponseline_id "+c_rfqresponseline_id+" cb_winner : "+cb_winner.isSelected());
				
				bpcnt++;
			}
			DB.close(rs, pstmt);
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	/**
	 * 	Get Array of RFQ
	 *	@return RFQ
	 */
	private KeyNamePair[] getRFQList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "SELECT cr.c_rfq_id,cr.documentno "
				+ " FROM c_rfq cr "
				+ " WHERE cr.ad_client_id="+AD_Client_ID+" "
						+ " and cr.docstatus in('CO', 'CL') "
						+ " and cr.isActive='Y' "
						+" and cr.ad_org_id="+AD_Org_ID 
						+" and exists ("
						+ "  \n"
						+ "select 1\n"
						+ "  from  \n"
						+ " (\n"
						+ " select \n"
						+ " 	coalesce((select coalesce(sum(col.qtyordered),0) from c_orderline col where col.m_product_ID = rfqData.m_product_ID\n"
						+ " 		and  col.c_rfqresponse_id  = rfqData.c_rfqresponse_id and col.line < 9000000 and col.isactive ='Y' ),0) orderQty\n"
						+ " 		,coalesce( max(finalQty),0) rfqQty, rfqData.c_rfq_id\n"
						+ " from \n"
						+ " (\n"
						+ " select  coalesce(acrlq.quotationqty,rfql.qty ) finalQty\n"
						+ " , (select crfql.c_rfq_id from c_rfqline crfql where crfql.c_rfqline_id  = acrl.c_rfqline_id fetch first row only  ) c_rfq_id\n"
						+ " , (select crfql.m_product_ID from c_rfqline crfql where crfql.c_rfqline_id  = acrl.c_rfqline_id fetch first row only  ) m_product_ID\n"
						+ " , acr.c_rfqresponse_id, rfql.c_rfqline_id\n"
						+ "    from c_rfqresponse acr   \n"
						+ "    join c_rfqresponseline acrl on (acr.c_rfqresponse_ID = acrl.c_rfqresponse_ID) \n"
						+ "    join C_RfQLineQty rfql on (rfql.c_rfqline_id  = acrl.c_rfqline_id ) \n"
						+ "    join c_rfqresponselineqty acrlq  on (acrlq.c_rfqresponseline_ID = acrl.c_rfqresponseline_ID) \n"
						//+ "   where  acrl.IsSelectedWinnerRecommend ='Y' "
						+ " where acr.c_rfq_id  = cr.c_rfq_id  \n"
						+ "    ) rfqData\n"
						+ " group by rfqData.c_rfqresponse_id, rfqData.c_rfqline_id, rfqData.m_product_ID,rfqData.c_rfq_id\n"
						+ " )rfqData1\n"
						+ " where coalesce(rfqqty,0) - coalesce(orderQty,0) > 0"
						/*+ ""
						+ "select 1 from c_rfqresponse rs where "
								+ " AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())+" and isActive ='Y'\n"
								+ " and rs.c_rfq_id =  cr.c_rfq_id"
								+ " and exists (select 1 from   c_rfqresponseline resl where resl.c_rfqresponse_id= rs.c_rfqresponse_id  "
								+ "			and resl.IsSelectedWinnerRecommend ='Y' )"
								//+ " and coalesce(rs.C_Order_ID,0) <= 0 "
								+ " and exists (select 1 from   c_orderline cl where cl.c_rfqresponse_id= rs.c_rfqresponse_id )"
								*/
								+ " ) "
						+  " order by documentno ";	
					
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	private void CheckAndRank(int rfq_id)
	{
		if(AD_Org_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Organization.");
			return;
		}
		if(RFQResponseListData != null && RFQResponseListData.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		processname ="%Rank Responses%";
		boolean ranked=callProcess(rfq_id,processname);
		if(ranked)
		{
			FDialog.warn(m_WindowNo, form, "", "Ranking done");
		}
		else
		{
			FDialog.error(m_WindowNo, form, "", "Please complete Respose Line Before Rank");
			return;
		}
	}
	
	private void checkRFQReposePrice(int response_id)
	{
		ArrayList price_list = new ArrayList();
		String sql = "select c_rfqresponselineqty_id, coalesce(reslq.price,0) as price\n"
				+ "from c_rfqresponse res\n"
				+ "join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
				+ "join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
				+ "where res.c_rfqresponse_id="+response_id+"";
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				int c_rfqresponse_id=rs.getInt(1);
				BigDecimal price=rs.getBigDecimal(2);
				price_list.add(price);
			}
			DB.close(rs, pstmt);
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		for(int i=0;i<price_list.size();i++ )
		{
			BigDecimal price = (BigDecimal) price_list.get(i);
			if(price.compareTo(Env.ZERO)<=0)
			{
				price_list.clear();
				FDialog.error(m_WindowNo, form, "Error", "Please Update Price before complete.");
				return;
			}
		}
		processname ="%Check Complete%";
		boolean completed=callProcess(response_id,processname);
		if(completed)
		{
			FDialog.warn(m_WindowNo, form, "", "Completed.");
			return;
		}
		else
		{
			FDialog.error(m_WindowNo, form, "Error", "Not Completed, May be no price");
			return;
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
	

	
	
/*	private void getRFQResponseData() 
	{
		String org_ext="";
		String rfq_ext="";
		
		if(AD_Org_ID>0) org_ext=" and res.ad_org_id="+AD_Org_ID+"";
		if(c_rfq_id>0) rfq_ext=" and res.c_rfq_id="+c_rfq_id+"";
		
		String sql=" select res.c_rfqresponse_id,res.c_bpartner_id,res.ranking as bprank,p.m_product_id,reslq.ranking as productrank\n"
				+ "from c_rfqresponse res\n"
				+ "join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
				+ "join c_rfqline rl on(resl.c_rfqline_id=rl.c_rfqline_id)\n"
				+ "join m_product p on(rl.m_product_id=p.m_product_id)\n"
				+ "join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
				+ "where res.AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())+" and res.isActive ='Y'\n"
				+ ""+org_ext+" "+rfq_ext+" \n"
				+ " order by res.ranking ";

		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				int c_rfqresponse_id=rs.getInt(1);
				int c_bpartner_id=rs.getInt(2);
				int bprank=rs.getInt(3);
				int m_product_id=rs.getInt(4);
				int productrank=rs.getInt(5);
				
				RFQResponseListData.add(c_rfqresponse_id);
				RFQResponseListData.add(c_bpartner_id);
				RFQResponseListData.add(bprank);
				RFQResponseListData.add(m_product_id);
				RFQResponseListData.add(productrank);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
	}
	*/
	private void getRFQResponseData() 
	{
		String org_ext="";
		String rfq_ext="";
		
		if(AD_Org_ID>0) org_ext=" and ad_org_id="+AD_Org_ID+"";
		if(c_rfq_id>0) rfq_ext=" and c_rfq_id="+c_rfq_id+"";
		
		String sql=" select c_rfqresponse_id from c_rfqresponse where "
				+ " AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())+" and isActive ='Y'\n"
				+ ""+org_ext+" "+rfq_ext+" order by ranking";
		
		/*String sql="select c_rfqresponse_id from c_rfqresponseline where c_rfqresponse_id in( \n"
				+" select c_rfqresponse_id from c_rfqresponse where  AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())+" \n"
				+ "and isActive ='Y' "+org_ext+" "+rfq_ext+"  order by ranking)";*/

		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				int c_rfqresponse_id=rs.getInt(1);
				RFQResponseListData.add(c_rfqresponse_id);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
	}
	
	private ArrayList getRFQResponseData1() 
	{
		String org_ext="";
		String rfq_ext="";
		
		if(AD_Org_ID>0) org_ext=" and res.ad_org_id="+AD_Org_ID+"";
		if(c_rfq_id>0) rfq_ext=" and res.c_rfq_id="+c_rfq_id+"";
		
		String sql=" select c_rfqresponse_id from c_rfqresponseline where "
				+ " AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())+" and isActive ='Y'\n"
				+ ""+org_ext+" "+rfq_ext+" order by ranking";
		
		/*
		String sql="select res.c_rfqresponse_id\n"
				+ " from c_rfqresponse res\n"
				+ " join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
				+ " join c_rfqline rl on(resl.c_rfqline_id=rl.c_rfqline_id)\n"
				+ " join m_product p on(rl.m_product_id=p.m_product_id)\n"
				+ " join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
				+ " where res.AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())+" and res.isActive ='Y'\n"
				+ " "+org_ext+" "+rfq_ext+" \n"
				+ " order by res.ranking ;";
		*/
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				int c_rfqresponse_id=rs.getInt(1);
				RFQResponseListData1.add(c_rfqresponse_id);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return RFQResponseListData1;
	}
	
	private ArrayList getResponseLine(int response_ID){
		ArrayList data1=new ArrayList();

		String sql = "Select c_rfqresponseline_id from c_rfqresponseline where c_rfqresponse_id= "+response_ID
				+" and isActive='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data1;
	}
	
	private void getFilteredData() 
	{
		RFQResponseListData.clear();
		BPLabelList.clear();
		m_completebtnList.clear();
		winner_selection_List.clear();
		createPObtnLabelList.clear();
		responseLine_List.clear();
		winnerMap.clear();
		//============ayesha
		recommendedwinner_selection_List.clear();
		comments_List.clear();
		responselinelist.clear();
		m_selectionList.clear();
		responseList.clear();
		//end
		getRFQResponseData();
		clearAll();
		for(int i= 0; i<RFQResponseListData.size();i++) {
			int ln=(int)RFQResponseListData.get(i);
			display_Line(ln, i+1);
		}
	}

	private boolean callProcess( int record_id,String processname)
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
		if(processname.equals("%Check Complete%"))
		{
			pp=new RfQResponseCComplete();
		}
		else if(processname.equals("%Rank Responses%"))
		{
			pp=new RfQResponseRank();
		}
		ok=pp.startProcess(Env.getCtx(), m_pi,trx);
		//completeBtn = new Button("Completed");
		//btnlabel="Completed";
		//completeBtn.setLabel(btnlabel);
		//getFilteredData();
		return ok;
		}
	
}