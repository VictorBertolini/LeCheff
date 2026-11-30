<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="css/style.css">
    <title>Le Cheff</title>
</head>
<body>

    <jsp:include page="/components/header.jsp" />

    <h1 id="lecheff__h1">Le Cheff</h1>

        <p class="lecheff__texto">
            Alta gastronomia na sua casa ou no seu evento. Escolha os pratos, informe a data,
            o endereço e quantas pessoas vão participar, e o Chef Signorelli cuida do resto.
        </p>

        <section class="lecheff__cards">
            <fieldset class="lecheff__fieldset">
                <legend>1. Escolha</legend>
                <p>Monte o seu menu com entradas, pratos principais e sobremesas.</p>
            </fieldset>

            <fieldset class="lecheff__fieldset">
                <legend>2. Agende</legend>
                <p>Informe a data, o endereço e a quantidade de convidados.</p>
            </fieldset>

            <fieldset class="lecheff__fieldset">
                <legend>3. Aproveite</legend>
                <p>O cheff confirma o pedido e prepara tudo no dia do evento.</p>
            </fieldset>
        </section>

    <section class="lecheff__section">
        <a href="login.jsp" class="lecheff__button">Login</a>
        <a href="cadastro.jsp" class="lecheff__button">Cadastrar</a>
    </section>

    <jsp:include page="/components/footer.jsp" />

</body>
</html>