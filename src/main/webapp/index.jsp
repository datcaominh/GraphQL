<html>
<head><title>GraphQL Demo</title></head>
<body>
  <h1>Products</h1>
  <div id="products"></div>

<script>
async function fetchProducts() {
  const res = await fetch("graphql", {
    method: "POST",
    headers: {"Content-Type":"application/json"},
    body: JSON.stringify({query: "{ allProductsSortedByPriceAsc { id title price } }"})
  });
  const data = await res.json();
  document.getElementById("products").innerHTML = 
    data.data.allProductsSortedByPriceAsc.map(p=> `<p>${p.title} - ${p.price}</p>`).join("");
}
fetchProducts();
</script>
</body>
</html>
