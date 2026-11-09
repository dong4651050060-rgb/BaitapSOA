const express = require("express");
const dotenv = require("dotenv");

dotenv.config();

const authRouter = require("./routes/auth");
const helloRouter = require("./routes/hello");
const swaggerUi = require("swagger-ui-express");
const swaggerDocument = require("./swagger");
const app = express();

app.use(express.json());

// Router đăng nhập và xác thực
app.use("/api-docs", swaggerUi.serve, swaggerUi.setup(swaggerDocument));
app.use("/", authRouter);

// Router Hello World
app.use("/", helloRouter);

const PORT = process.env.PORT || 5000;

app.listen(PORT, () => {
    console.log(`Server running at http://localhost:${PORT}`);
});