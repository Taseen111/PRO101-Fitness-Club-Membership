import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** PRO101 Fitness Club Membership Management System.
 * Demonstration rates: Basic $30, Standard $45, Premium $60 per month.
 * Personal training adds $25/month. Confirm plan rates with lecturer.
 */
public class FitnessClubApp extends JFrame {
    private static final double BASIC=30, STANDARD=45, PREMIUM=60, TRAINING=25;
    private final JTextField name=new JTextField(16), age=new JTextField(16),
        phone=new JTextField(16), months=new JTextField(16), search=new JTextField(12);
    private final JComboBox<String> plan=new JComboBox<>(new String[]{"Basic","Standard","Premium"});
    private final JCheckBox training=new JCheckBox("Personal training (+$25/month)");
    private final JTextArea summary=new JTextArea(5,22);
    private final DefaultTableModel model=new DefaultTableModel(
        new String[]{"Member ID","Name","Age","Phone","Plan","Months","Total Fee ($)"},0) {
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);
    private final List<Member> members=new ArrayList<>();
    private int nextId=1;

    public FitnessClubApp(){
        super("Fitness Club Membership Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(950,620); setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout(10,10)); root.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        JLabel title=new JLabel("FITNESS CLUB MEMBERSHIP"); title.setFont(new Font("Arial",Font.BOLD,24));
        title.setForeground(new Color(82,30,160));
        JPanel header=new JPanel(new GridLayout(2,1)); header.add(title);
        header.add(new JLabel("Register members, manage records and calculate membership fees"));
        root.add(header,BorderLayout.NORTH);

        JPanel left=new JPanel(new BorderLayout(8,8));
        JPanel fields=new JPanel(new GridLayout(0,2,8,9)); fields.setBorder(BorderFactory.createTitledBorder("Member details"));
        addField(fields,"Full name:",name); addField(fields,"Age:",age); addField(fields,"Phone (optional):",phone);
        addField(fields,"Membership plan:",plan); addField(fields,"Duration (months):",months);
        fields.add(new JLabel("Additional service:")); fields.add(training); left.add(fields,BorderLayout.NORTH);
        JButton add=new JButton("Add Member & Calculate"), recalc=new JButton("Recalculate Selected"),
            remove=new JButton("Remove Selected"), clear=new JButton("Clear Form");
        JPanel actions=new JPanel(new GridLayout(0,1,5,5));
        actions.add(add); actions.add(recalc); actions.add(remove); actions.add(clear); left.add(actions,BorderLayout.CENTER);
        summary.setEditable(false); summary.setLineWrap(true);
        JScrollPane sumScroll=new JScrollPane(summary); sumScroll.setBorder(BorderFactory.createTitledBorder("Fee summary"));
        left.add(sumScroll,BorderLayout.SOUTH);

        JPanel right=new JPanel(new BorderLayout(8,8)); right.setBorder(BorderFactory.createTitledBorder("Member records"));
        right.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel find=new JPanel(new FlowLayout(FlowLayout.LEFT)); find.add(new JLabel("Search name or ID:")); find.add(search);
        JButton findBtn=new JButton("Search"), allBtn=new JButton("Show All"); find.add(findBtn); find.add(allBtn);
        right.add(find,BorderLayout.SOUTH);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,left,right); split.setResizeWeight(.4);
        root.add(split,BorderLayout.CENTER); setContentPane(root);

        add.addActionListener(e->addMember()); recalc.addActionListener(e->recalculate());
        remove.addActionListener(e->removeSelected()); clear.addActionListener(e->clearForm());
        findBtn.addActionListener(e->searchMembers()); allBtn.addActionListener(e->refresh(members));
    }
    private void addField(JPanel p,String label,Component c){p.add(new JLabel(label));p.add(c);}
    private int number(String s,String field){
        if(s.trim().isEmpty()) throw new IllegalArgumentException(field+" is required.");
        try{return Integer.parseInt(s.trim());}
        catch(NumberFormatException e){throw new IllegalArgumentException(field+" must be a whole number.");}
    }
    private void addMember(){
        try{
            String n=name.getText().trim(); if(n.isEmpty()) throw new IllegalArgumentException("Please enter the member's full name.");
            int a=number(age.getText(),"Age"), m=number(months.getText(),"Duration");
            if(a<16||a>100) throw new IllegalArgumentException("Age must be between 16 and 100.");
            if(m<1||m>36) throw new IllegalArgumentException("Duration must be between 1 and 36 months.");
            String p=(String)plan.getSelectedItem(); boolean t=training.isSelected();
            Member x=new Member(nextId++,n,a,phone.getText().trim(),p,m,t,calculateFee(p,m,t));
            members.add(x); refresh(members); summary.setText(x.details()); clearInputs();
        }catch(IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Input error",JOptionPane.ERROR_MESSAGE);
        }
    }
    public static double calculateFee(String p,int m,boolean t){
        if(m<1||m>36) throw new IllegalArgumentException("Months must be 1 to 36.");
        double rate;
        if("Basic".equals(p)) rate=BASIC; else if("Standard".equals(p)) rate=STANDARD;
        else if("Premium".equals(p)) rate=PREMIUM; else throw new IllegalArgumentException("Invalid membership plan.");
        return (rate+(t?TRAINING:0))*m;
    }
    private void recalculate(){
        int r=table.getSelectedRow(); if(r<0){message("Select a member record first.");return;}
        Member x=members.get(table.convertRowIndexToModel(r)); x.fee=calculateFee(x.plan,x.months,x.training);
        refresh(members); summary.setText(x.details());
    }
    private void removeSelected(){
        int r=table.getSelectedRow(); if(r<0){message("Select a member record to remove.");return;}
        members.remove(table.convertRowIndexToModel(r)); refresh(members); summary.setText("Selected member removed.");
    }
    private void searchMembers(){
        String q=search.getText().trim().toLowerCase(); if(q.isEmpty()){refresh(members);return;}
        List<Member> found=new ArrayList<>();
        for(Member x:members) if(x.name.toLowerCase().contains(q)||String.valueOf(x.id).equals(q)) found.add(x);
        refresh(found); if(found.isEmpty()) summary.setText("No matching members found.");
    }
    private void refresh(List<Member> list){
        model.setRowCount(0);
        for(Member x:list) model.addRow(new Object[]{x.id,x.name,x.age,x.phone.isEmpty()?"Not provided":x.phone,
            x.plan,x.months,String.format("%.2f",x.fee)});
    }
    private void clearInputs(){name.setText("");age.setText("");phone.setText("");months.setText("");plan.setSelectedIndex(0);training.setSelected(false);}
    private void clearForm(){clearInputs();search.setText("");summary.setText("");table.clearSelection();refresh(members);}
    private void message(String s){JOptionPane.showMessageDialog(this,s,"Information",JOptionPane.INFORMATION_MESSAGE);}
    private static class Member{
        int id,age,months; String name,phone,plan; boolean training; double fee;
        Member(int id,String n,int a,String ph,String p,int m,boolean t,double f){
            this.id=id;name=n;age=a;phone=ph;plan=p;months=m;training=t;fee=f;
        }
        String details(){return "Member ID: "+id+"\nName: "+name+"\nPlan: "+plan+"\nDuration: "+months+
            " month(s)\nPersonal training: "+(training?"Included":"Not included")+"\nTotal fee: $"+String.format("%.2f",fee);}
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new FitnessClubApp().setVisible(true));}
}