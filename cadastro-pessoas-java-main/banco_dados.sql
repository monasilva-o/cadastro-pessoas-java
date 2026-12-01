drop database if exists cadastro_pessoa;
create database cadastro_pessoa;
use cadastro_pessoa;

create table pessoa(
	id       INT AUTO_INCREMENT PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    endereco VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL);

create table pessoa_fisica(
	pessoa_id INT PRIMARY KEY,
    cpf       VARCHAR(14) NOT NULL,
    FOREIGN KEY(pessoa_id) REFERENCES 
     pessoa(id) ON DELETE CASCADE);
     
create table pessoa_juridica(
	pessoa_id     INT PRIMARY KEY,
    cnpj          VARCHAR(18) NOT NULL,
    nome_fantasia VARCHAR(100),
    FOREIGN KEY (pessoa_id) REFERENCES
     pessoa(id) ON DELETE CASCADE);

create table produto(
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    preco         DOUBLE NOT NULL,
    estoque       INT NOT NULL,
    fornecedor_id INT NOT NULL,
    FOREIGN KEY (fornecedor_id) REFERENCES pessoa_juridica(pessoa_id));

create table venda(
    id         INT AUTO_INCREMENT PRIMARY KEY,
    data_venda DATETIME DEFAULT CURRENT_TIMESTAMP,
    cliente_id INT NOT NULL,
    FOREIGN KEY (cliente_id) REFERENCES pessoa_fisica(pessoa_id));

create table item_venda(
    id             INT AUTO_INCREMENT PRIMARY KEY,
    venda_id       INT NOT NULL,
    produto_id     INT NOT NULL,
    quantidade     INT NOT NULL,
    valor_unitario DOUBLE NOT NULL,
    FOREIGN KEY (venda_id)   REFERENCES venda(id),
    FOREIGN KEY (produto_id) REFERENCES produto(id));

insert pessoa(nome, endereco, email)
 values('Pessoa1', 'end1','email1');
insert pessoa_fisica(pessoa_id, cpf)
 values(LAST_INSERT_ID(),'11122233344');

insert pessoa(nome, endereco, email)
 values('Pessoa2', 'end2','email2');
 insert pessoa_juridica(pessoa_id, cnpj, 
   nome_fantasia)
   values(LAST_INSERT_ID(),'0000000111','Nome fantasia');

select * from pessoa; 

SELECT 
 p.*, pf.cpf, pj.cnpj, pj.nome_fantasia
FROM pessoa p
 LEFT JOIN pessoa_fisica pf 
	ON p.id = pf.pessoa_id
 LEFT JOIN pessoa_juridica pj
    ON p.id = pj.pessoa_id
ORDER BY p.id;

select * from pessoa;
select * from pessoa_fisica;
select * from pessoa_juridica;

insert pessoa(nome, endereco, email)
  values('Pessoa3', 'end3','email3');

insert pessoa_fisica(pessoa_id, cpf)
 values(LAST_INSERT_ID(),'33333333333');