import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

class Edge implements Comparable<Edge> {
    int u, v, weight;
    Edge(int u, int v, int w) { this.u = u; this.v = v; this.weight = w; }
    public int compareTo(Edge e) { return this.weight - e.weight; }
}

class UnionFind {
    int[] parent, rank;
    UnionFind(int n) { parent = new int[n]; rank = new int[n]; for(int i=0;i<n;i++) parent[i]=i; }
    int find(int x) { if(parent[x]!=x) parent[x]=find(parent[x]); return parent[x]; }
    void union(int x,int y){ int px=find(x), py=find(y); if(px==py) return; if(rank[px]<rank[py]) parent[px]=py; else{ parent[py]=px; if(rank[px]==rank[py]) rank[px]++; } }
}

public class DynamicMST extends JPanel {
    int n = 6; // number of nodes
    List<Edge> edges = new ArrayList<>();
    List<Edge> mst = new ArrayList<>();

    public DynamicMST() {
        // Initial edges
        edges.add(new Edge(0,1,4));
        edges.add(new Edge(0,2,3));
        edges.add(new Edge(1,2,1));
        edges.add(new Edge(1,3,2));
        edges.add(new Edge(2,3,4));
        edges.add(new Edge(3,4,2));
        edges.add(new Edge(4,5,6));
        computeMST();
    }

    void computeMST() {
        mst.clear();
        Collections.sort(edges);
        UnionFind uf = new UnionFind(n);
        for(Edge e: edges){
            if(uf.find(e.u)!=uf.find(e.v)){
                uf.union(e.u,e.v);
                mst.add(e);
            }
        }
        repaint(); // redraw graph
    }

    // Add a new edge dynamically
    void addEdge(int u, int v, int w){
        edges.add(new Edge(u,v,w));
        computeMST();
    }

    // Remove an edge dynamically
    void removeEdge(int u, int v){
        edges.removeIf(e-> (e.u==u && e.v==v) || (e.u==v && e.v==u));
        computeMST();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int[][] pos = {{50,50},{150,50},{250,50},{100,150},{200,150},{150,250}};
        // Draw edges
        for(Edge e: edges){
            int x1=pos[e.u][0], y1=pos[e.u][1], x2=pos[e.v][0], y2=pos[e.v][1];
            g2.setColor(mst.contains(e)?Color.RED:Color.GRAY);
            g2.setStroke(new BasicStroke(mst.contains(e)?3:1));
            g2.drawLine(x1,y1,x2,y2);
            g2.drawString(""+e.weight,(x1+x2)/2,(y1+y2)/2);
        }
        // Draw nodes
        for(int i=0;i<n;i++){
            g2.setColor(Color.BLUE);
            g2.fillOval(pos[i][0]-10,pos[i][1]-10,20,20);
            g2.setColor(Color.WHITE);
            g2.drawString(""+i,pos[i][0]-5,pos[i][1]+5);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Dynamic MST Visualization");
        DynamicMST panel = new DynamicMST();

        // GUI buttons
        JButton add = new JButton("Add Edge");
        JButton remove = new JButton("Remove Edge");
        JPanel buttons = new JPanel();
        buttons.add(add); buttons.add(remove);

        add.addActionListener(e->{
            String input = JOptionPane.showInputDialog("Enter u,v,weight (comma separated)");
            String[] parts = input.split(",");
            int u=Integer.parseInt(parts[0]), v=Integer.parseInt(parts[1]), w=Integer.parseInt(parts[2]);
            panel.addEdge(u,v,w);
        });

        remove.addActionListener(e->{
            String input = JOptionPane.showInputDialog("Enter u,v to remove edge");
            String[] parts = input.split(",");
            int u=Integer.parseInt(parts[0]), v=Integer.parseInt(parts[1]);
            panel.removeEdge(u,v);
        });

        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);
        frame.add(buttons, BorderLayout.SOUTH);
        frame.setSize(400,400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
