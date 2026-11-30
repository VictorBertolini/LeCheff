<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="css/style.css">
    <title>Le Cheff</title>
</head>
<body>

    <jsp:include page="/components/header.jsp" />

    <h1 id="lecheff__h1">Ambiente do Cliente</h1>

    <h2>Seus pedidos:</h2>
     <jsp:include page="/components/upload_form.jsp">
            <jsp:param name="contexto" value="cliente" />
        </jsp:include>
     <jsp:include page="/components/lista_arquivos.jsp">
            <jsp:param name="contexto" value="cliente" />
        </jsp:include>
     <jsp:include page="/components/lista_arquivos.jsp">
            <jsp:param name="contexto" value="cheff" />
        </jsp:include>

    <jsp:include page="/components/footer.jsp" />
</body>
</html>