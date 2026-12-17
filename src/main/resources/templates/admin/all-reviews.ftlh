<#ftl output_format="HTML">
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="_csrf" content="${_csrf.token}">
    <meta name="_csrf_header" content="${_csrf.headerName}">
    <link rel="stylesheet" href="/admin/css/style.css">
    <link rel="stylesheet" href="/admin/css/prov.css">
    <link rel="icon" type="image/png" href="/admin/image/paw.png">
    <title>PawCare</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.8/dist/umd/popper.min.js"
            integrity="sha384-I7E8VVD/ismYTF4hNIPjVp/Zjvgyol6VFvRkX/vR+Vc4jQkC+hVqc2pM8ODewa9r"
            crossorigin="anonymous"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.min.js"
            integrity="sha384-0pUGZvbkm6XF6gxjEnlmuGrJXVbNuzT9qBBavbLwCsOGabYfZo0T0to5eqruptLy"
            crossorigin="anonymous"></script>
</head>
<body>
<header>
    <h1>PawCare
        <img src="/admin/image/paw.png" alt="paw" width="75" height="75">
    </h1>
</header>

<nav>
    <ul>
        <li><a href="/home">Home</a></li>
        <li><a href="/customers/services">Services</a></li>
        <li><a href="/customers/register">Signup</a></li>
        <li><a href="/customers/login">Login</a></li>
    </ul>
    <form action="/admin/logout" method="post" style="text-align:center;margin-top:8px">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
        <button type="submit" class="btn btn-secondary btn-sm">Log out</button>
    </form>
</nav>

<section class="admin-section">
    <h2>All Reviews</h2>
    <div class="content-box">
        <table class="table mt-3">
            <thead>
            <tr>
                <th>Review ID</th>
                <th>Customer</th>
                <th>Provider</th>
                <th>Rating</th>
                <th>Comment</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody id="userTableBody">
            <#list allReviews as review>
                <tr>
                    <td>${review.id?c}</td>
                    <td>${(review.customer.name)!"Unknown"}</td>
                    <td>${(review.service.provider.name)!"Unknown"}</td>
                    <td>${review.rating}</td>
                    <td>${review.content!""}</td>
                    <td>
                        <#if review.flagged>
                            <button class="btn btn-warning btn-sm" disabled>Flagged</button>
                        <#else>
                            <button class="btn btn-warning btn-sm flag-review" data-review-id="${review.id?c}">Flag</button>
                        </#if>
                    </td>
                </tr>
            </#list>
            </tbody>
        </table>
    </div>
</section>

<div class="text-center mt-3">
    <a href="/admin/adminPanel" class="btn btn-secondary">Back to Admin Panel</a>
    <a href="/admin/reviews/flagged-reviews" class="btn btn-primary">View Flagged Reviews</a>
</div>

<script src="/admin/js/allReviews.js"></script>
</body>
</html>
