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

    <h1 id="lecheff__h1">Contato</h1>

    <p class="lecheff__texto">
        Ficou com alguma dúvida sobre os pratos, as datas ou como funciona o serviço?
        Fale com a gente por um dos canais abaixo.
    </p>

    <section class="lecheff__cards">
        <fieldset class="lecheff__fieldset">
            <legend>Instagram</legend>
            <p><a href="https://www.instagram.com/chef_signorelli/" target="_blank">@chef_signorelli</a></p>
        </fieldset>

        <fieldset class="lecheff__fieldset">
            <legend>Email</legend>
            <p>contato@lecheff.com</p>
        </fieldset>

        <fieldset class="lecheff__fieldset">
            <legend>WhatsApp</legend>
            <p>(34) 90000-0000</p>
        </fieldset>
    </section>

    <jsp:include page="/components/footer.jsp" />

</body>
</html>