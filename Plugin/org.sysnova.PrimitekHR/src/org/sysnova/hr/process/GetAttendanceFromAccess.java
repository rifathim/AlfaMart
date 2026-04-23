package org.sysnova.hr.process;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.StringTokenizer;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.hr.model.X_HR_HOSwSummery;
import org.sysnova.hr.model.X_HR_HOSwape;

/**
 * GetAttendance
 * Author shyamal@sysnova.com 
 * Date: 17-06-2025
*/
public class GetAttendanceFromAccess extends SvrProcess {

	//@Override
	String RecordType="S";
	private static Connection con=null;
	static Connection conn=null;
	private static ResultSet rset=null;
	String pdept="Primitek";
	
	static PreparedStatement sql1;
	
	protected void prepare() {
		
	}

	@Override
	protected String doIt() throws Exception {
		CheckAccessData();
		///CheckDataCard();
		///GetDataCard();
		String msg ="completed";
		return msg;
	}
	
	private void CheckAccessData() throws SQLException, ClassNotFoundException
	{
		Connection postgresCon= connectToRemoteForInsertdata();
		if(postgresCon!=null)
		{
		 int count=0;
		 int HR_HOSwape_ID=0;
		 String databasePath = "/u01/accessdb/att2000.mdb";
	        String url = "jdbc:ucanaccess://" + databasePath;
	        try {
	            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
	            System.out.println("UCanAccess driver loaded successfully.");
	        } catch (ClassNotFoundException e) {
	            System.err.println("UCanAccess driver NOT found!");
	            e.printStackTrace();
	        }
	        try (Connection conn = DriverManager.getConnection(url);
	            Statement stmt = conn.createStatement();
	        	ResultSet rs = stmt.executeQuery("SELECT USERID,CHECKTIME FROM CHECKINOUT "))
	        {
	            while (rs.next()) {
	            	HR_HOSwape_ID=HR_HOSwape_ID+1;
	            	String usreid = rs.getString("USERID");
	            	Timestamp datetime = rs.getTimestamp("CHECKTIME");
	                System.out.println("usreid: " + usreid +" datetime:" +datetime);
					try{
					        // SQL INSERT query
					        String insertSQL = "INSERT INTO HR_HOSwape (work_no, dt_date,ad_client_id,ad_org_id,createdby,updatedby,HR_HOSwape_ID,value) "
					        		+ " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
					        PreparedStatement pstmt = postgresCon.prepareStatement(insertSQL);
					            pstmt.setString(1,usreid);
					            pstmt.setTimestamp(2,datetime);
					            pstmt.setInt(3, 1000000);
					            pstmt.setInt(4, 1000000);
					            pstmt.setInt(5, 0);
					            pstmt.setInt(6, 0);
					            pstmt.setInt(7, HR_HOSwape_ID);
					            pstmt.setString(8, ""+HR_HOSwape_ID);

					            // Execute insert
					            int rowsAffected = pstmt.executeUpdate();
						
						///saveAccessData(usreid,datetime);
						System.out.println("Record inserting:"+count);
						}
						catch(Exception e)
						{
							System.out.println(e);
						}
	            

	        }
   }catch (Exception e) {
       e.printStackTrace();
   }
	}
	}

	private void saveAccessData(String usreid,Timestamp datetime) throws SQLException
	{
		X_HR_HOSwape swape= new X_HR_HOSwape(getCtx(), 0, get_TrxName());
		swape.setAD_Org_ID(Env.getAD_Org_ID(getCtx()));
		swape.setwork_no(usreid);
		swape.setdt_date(datetime);
		swape.setDept(pdept);
		swape.save();
	}
	
	private Connection connectToRemoteForInsertdata() throws ClassNotFoundException {
	        // Database credentials and URL
		Connection conn=null;
		/// String url = "jdbc:postgresql://10.0.1.135:5432/idempieretest";
		String url = "jdbc:postgresql://localhost:8888/idempieretest";
		String user = "adempiere";
	        String password = "Black_Rabbit@9876";
	        Class.forName("org.postgresql.Driver");
	        // SQL INSERT query
	        try {
	        	conn = DriverManager.getConnection(url, user, password);

	        } catch (SQLException e) {
	            System.out.println("Database error:");
	            e.printStackTrace();
	        }
	        return conn;
	    }
		

	@SuppressWarnings("deprecation")
	private void CheckDataCard() throws ParseException {
		int count1=0;
		try {
			connectURL();
			ResultSet rs=null;
			ResultSet rset1=null;
			PreparedStatement sql = null;
			PreparedStatement sql1,sql2;
			String dt2 = null;
			Timestamp CheckedDate = null;
			Timestamp ExistDate = null;
				if(con==null)
				{
					throw new ParseException("Attendance machine connection not found",0);
				}
				sql1 = con.prepareStatement("select max(punch_time) as date1 from iclock_transaction "); //deviceID IN(1,2,3,4)
				rset = sql1.executeQuery();
				while(rset.next())
				{
					CheckedDate = rset.getTimestamp(1);
					sql2 = DB.prepareStatement("select max(dt_date) from HR_HOSwape where dept like '%"+pdept+"%'");
					rset1 = sql2.executeQuery();
					while(rset1.next())
					{
						ExistDate = rset1.getTimestamp(1);
						System.out.println(ExistDate);
						if(ExistDate== null)
						{
							String s = "2025-05-31 00:00:00";

							SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							java.util.Date date = sdf.parse(s);
							java.sql.Timestamp dat1 = new java.sql.Timestamp(date.getTime());
							ExistDate = dat1;
						}
					}
					
					sql2.close();
					rset1.close();
					rset1=null;

					if(ExistDate.compareTo(CheckedDate)==0)
					{
						System.out.println("no new data in data_card");
					}
					else
					{
						Timestamp DTData = null;
						String NSql = null;
						NSql = "Select punch_time as date1,emp_code from " 
								+ " iclock_transaction  "
								//+ " Where FROM_UNIXTIME(timestamp) >= '"+ExistDate+"' "
								+ " Where punch_time >= ('"+ExistDate+"') " ;

						PreparedStatement pstmt1 = con.prepareStatement(NSql);		
						rs = pstmt1.executeQuery();
						while(rs.next())
						{
							String w_no = rs.getString(2);
							w_no = w_no.replaceAll("^0*", ""); //omit Leading zero's from string
							
							String p="select AD_Org_ID from hr_employee where value='"+w_no+"'";
							int orgId=DB.getSQLValue(null, p);
							if(orgId<=0) continue;
							DTData = rs.getTimestamp(1);
							if(DTData!=null  && w_no != null)
							{
							try{
								X_HR_HOSwape swape= new X_HR_HOSwape(getCtx(), 0, get_TrxName());
									swape.setAD_Org_ID(Env.getAD_Org_ID(getCtx()));
									swape.setwork_no(w_no);
									swape.setdt_date(DTData);
									swape.setDept(pdept);
									swape.save();
								count1++;
								System.out.println("Record inserting:"+count1);
								}
								catch(Exception e)
								{
									System.out.println(e);
								}
							}
						}
						pstmt1.close();
						rs.close();
					}
			}
			System.out.println(count1 + " rows are inserted in HR_HOSwape table");
			con.close();
			rset.close();
			System.out.println("Successful");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void connectURL() throws SQLException
	{
	     String connectionUrl = "jdbc:sqlserver://103.17.181.90:1433;" + "databaseName=zkbiotime; encrypt=false;trustServerCertificate=false";
	      try {
	         Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	         System.out.println("Driver okay");
	         con = DriverManager.getConnection(connectionUrl,"warehouse","N@afco$$2025^&");//user,password 
	         System.out.println("Connection Made");
	      }
	      catch (Exception e) {
	         e.printStackTrace();
	      }
	      finally {
	      }
	}
	
	@SuppressWarnings("deprecation")
	private void GetDataCard() throws SQLException, ParseException {
		ResultSet rset=null;
		String sql;
		PreparedStatement sql1;
		ResultSet rt;
		PreparedStatement sql2 = null;
		ResultSet rset1;
		ResultSet rset2=null;
		int count = 0;
		String time11 = null;
		StringBuffer nsql = new StringBuffer("");
		PreparedStatement pstmt=null;
		ResultSet rset3=null;
		ResultSet rset4=null;
			
			ResultSet rs=null;
			
			sql1 = DB.prepareStatement("select max(maxentry) from HR_HOSwSummery where dept like '%"+pdept+"%'");
			rset1= sql1.executeQuery();
			sql1 = DB.prepareStatement("select min(date1) \n"
					+ "from\n"
					+ "(\n"
					+ "select max(dt_date::date) as date1 from HR_HOSwape where dept ilike '%"+pdept+"%'\n"
					+ "union\n"
					+ "select max(attend_date::date) as date1 from t_attendance ta \n"
					+ ") as p");
			rset2 = sql1.executeQuery();
			
			if(rset1.next() && rset2.next())		//to stop repeated values in HR_HOSwSummery and run for new data
			{
				java.util.Date mdate = rset1.getDate(1);
				System.out.println(mdate);
				if(mdate==null)
				{
					java.text.DateFormat df = new SimpleDateFormat("yyyy-mm-dd");
					mdate = df.parse("2025-05-31");

				}
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				String datem = sdf.format(mdate);
				String date3 = datem.concat(" 01:01:01");
				String date4 = datem.concat(" 23:59:59");
				String sqld="delete from HR_HOSwSummery where minentry between '"+date3+"' and '"+date4+"'  and dept like '%"+pdept+"%'";
				PreparedStatement stmt=null;
				stmt=DB.prepareStatement(sqld);
				stmt.executeUpdate();
				stmt.close();
			
		
			sql=("(SELECT distinct to_date(CAST(EXTRACT(YEAR FROM dt_date) AS VARCHAR) ||'-'|| CAST(EXTRACT(MONTH FROM dt_date) AS VARCHAR) \n"
					+ "|| '-' || CAST(EXTRACT(DAY FROM dt_date) AS VARCHAR),'YYYY-MM-dd') AS timestamp ,\n"
					+ "card_no,work_no \n"
					+ "FROM HR_HOSwape \n"
					+ "where dt_date >= '"+mdate+"'  \n"
					+ "and  dept like '%"+pdept+"%' \n"
					+ "order by to_date(CAST(EXTRACT(YEAR FROM dt_date) AS VARCHAR) ||'-'|| CAST(EXTRACT(MONTH FROM dt_date) AS VARCHAR)\n"
					+ "|| '-' || CAST(EXTRACT(DAY FROM dt_date) AS VARCHAR),'YYYY-MM-dd')\n"
					+ ")\n"
					+ "union\n"
					+ "(\n"
					+ "select distinct (ta.attend_date::date)::timestamp as date1,card_no,emp.value as empid\n"
					+ "from t_attendance ta \n"
					+ "join ad_user u on(ta.userid::numeric=u.ad_user_id)\n"
					+ "join c_bpartner cb on(u.c_bpartner_id=cb.c_bpartner_id)\n"
					+ "join hr_employee emp on(cb.c_bpartner_id=emp.c_bpartner_id)\n"
					+ "where ta.attend_date::date >='"+mdate+"' \n"
					+ ")");
				
			PreparedStatement curgen = null;
			curgen = DB.prepareStatement(sql, get_TrxName());
			rset = curgen.executeQuery();
			while(rset.next())
			{
				System.out.println(rset.getDate(1));
				System.out.println(rset.getString(2));
				String datestr = rset.getString(1);
				SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
		    	Calendar c = Calendar.getInstance();
		    	c.setTime(df.parse(datestr));
		    	Timestamp dateTstmp = new Timestamp(c.getTimeInMillis());
		    	Date datee= new Date(dateTstmp.getTime());
				String work_no1 = rset.getString(3);
				SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
                String date = sdf1.format(datee);
				String id = rset.getString(2);
				String date1 = date.concat(" 01:01:01");
				String date2 = date.concat(" 23:59:59");
				System.out.println(date1);
				System.out.println(date2);
				
				if(work_no1 == null)
					continue;
				
				nsql = new StringBuffer("");
				
				/*
				nsql.append("select min(dt_date),max(dt_date),dc.work_no " +
							" from HR_HOSwape dc " +
							" where dc.dt_date between '"+date1+"' " +
							" and '"+date2+"'" +
							" and dc.work_no= '"+work_no1+"' " +
						    " group by dc.work_no");
				*/
				
				nsql.append("select min(dt_date),max(dt_date),dc.work_no,'S' as machinedata  \n"
						+ "from HR_HOSwape dc  \n"
						+ "where dc.dt_date between '"+date1+"' and '"+date2+"' and dc.work_no= '"+work_no1+"'  \n"
						+ "group by dc.work_no\n"
						+ "union\n"
						+ "select min(dt_date) as minentry,max(dt_date) as maxentry,empid,'A' as appdata\n"
						+ "from\n"
						+ "(\n"
						+ "select emp.value as empid,ta.attend_date::date as date1, (ta.attend_date::date||' '||ta.attend_time)::timestamp as dt_date\n"
						+ "from t_attendance ta \n"
						+ "join ad_user u on(ta.userid::numeric=u.ad_user_id)\n"
						+ "join c_bpartner cb on(u.c_bpartner_id=cb.c_bpartner_id)\n"
						+ "join hr_employee emp on(cb.c_bpartner_id=emp.c_bpartner_id)\n"
						+ "where ta.attend_date::date between '"+date1+"' and '"+date2+"' and emp.value= '"+work_no1+"'  \n"
						+ ") as p group by empid,dt_date::date");
				
				System.out.println(nsql);
				pstmt = DB.prepareStatement(nsql.toString(), get_TrxName());
				rs=pstmt.executeQuery();
				while(rs.next())
				{
					String Des = "No";
					System.out.println(rs.getString(1));
					System.out.println(rs.getString(2));
					System.out.println(rs.getString(3));
					String card_no = rs.getString(4);
					java.sql.Timestamp minentry = rs.getTimestamp(1);
					java.util.Date minen = rs.getDate(1);
					java.sql.Timestamp maxentry = rs.getTimestamp(2);
					String work_no = rs.getString(3);
					String name = getDayName(minentry,Locale.US);
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HHmmss");
					String dt2 = formatter.format(minentry);
					BigDecimal point = Env.ZERO;
					
					Calendar calendar = Calendar.getInstance();
					calendar.setTime(minentry);
			        System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
					Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
					System.out.println("day ok wk" +day_of_wk);
					
					StringTokenizer strt = new StringTokenizer(dt2, " ") ;
					while(strt.hasMoreTokens())
					{
						String date11 = strt.nextToken();
						time11 = strt.nextToken();
					}
			
					X_HR_HOSwSummery summary= new X_HR_HOSwSummery(getCtx(), 0, get_TrxName());
					summary.setAD_Org_ID(Env.getAD_Org_ID(getCtx()));
					summary.setWork_No(work_no);
					summary.setMinEntry(minentry);
					summary.setMaxEntry(maxentry);
					summary.setLate(Des);
					summary.setDept(pdept);
					summary.setPoint(point);
					summary.setCard_No(card_no);
					Boolean saved=summary.save();
					if(saved)
					{
						count++;
					}
				}
				if(pstmt!=null) pstmt.close();
				if(rs!=null) rs.close();
			}
			if(curgen!=null) curgen.close();
			if(rset!=null) rset.close();
			}
			if(sql1 != null) sql1.close();
			if (rset1!=null) rset1.close();
			if(sql2!=null ) sql2.close();
			if(rset2!=null) rset2.close();

			System.out.println(count + " rows are inserted HR_HOSwSummery table");
			System.out.println("completed");
		
		}	

	
   public static final String getDayName(final Timestamp minentry, final java.util.Locale locale)
     {
      SimpleDateFormat df=new SimpleDateFormat("EEEE",locale);
      return df.format(minentry);
     }
  }
	