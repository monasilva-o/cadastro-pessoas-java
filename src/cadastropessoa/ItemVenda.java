package cadastropessoa;

public class ItemVenda {
    private int id;
    private Produto produto;
    private int quantidade;
    private double valorUnitario;

    public ItemVenda(){
    }

    public ItemVenda(Produto produto, int quantidade, double valorUnitario){
        this.produto = produto;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
    }

    public int getId(){
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(double valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    //aqui o item guarda o próprio valor, então o subtotal usa ele e não o preço atual do produto
    public double getSubtotal() {
        return quantidade * valorUnitario;
    }
}