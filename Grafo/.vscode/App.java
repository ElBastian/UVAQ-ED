public class App {
    public static void main(String[] args) {
        Grafo g = new Grafo();

        g.addNode("A");
        g.addNode("B");
        g.addNode("C");
        g.addNode("D");
        g.addNode("E");
        g.addNode("F");
        g.addNode("G");
        g.addNode("H");
        g.addNode("I");
        g.addNode("J");
        g.addNode("K");

        g.addEdge("A", "B");
        g.addEdge("A", "C");
        g.addEdge("B", "D");
        g.addEdge("B", "E");
        g.addEdge("C", "F");
        g.addEdge("C", "G");
        g.addEdge("D", "H");
        g.addEdge("E", "H");
        g.addEdge("F", "I");
        g.addEdge("G", "K");
        g.addEdge("H", "J");


        //g.print();

        g.dfs("A");
        
    }
}