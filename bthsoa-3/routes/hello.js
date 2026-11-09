const express = require("express");
const authMiddleware = require("../middleware/authMiddleware");

const router = express.Router();

// GET /hello
router.get("/hello", authMiddleware, (req, res) => {
    res.json({
        message: "Hello World"
    });
});

module.exports = router;