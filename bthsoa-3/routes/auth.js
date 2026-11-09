const express = require("express");
const jwt = require("jsonwebtoken");

const router = express.Router();

// User
const user = {
    idUser: 1,
    userName: "admin",
    password: "123456"
};

// POST /login
router.post("/login", (req, res) => {
    const { userName, password } = req.body;

    if (userName !== user.userName || password !== user.password) {
        return res.status(401).json({
            message: "Sai username hoặc password"
        });
    }

    // JWT
    const token = jwt.sign(
        {
            idUser: user.idUser,
            userName: user.userName
        },
        process.env.JWT_SECRET,
        {
            expiresIn: "1h"
        }
    );

    res.json({
        message: "Đăng nhập thành công",
        token: token
    });
});

// POST /auth
router.post("/auth", (req, res) => {
    const authHeader = req.headers.authorization;

    if (!authHeader) {
        return res.status(401).json({
            message: "Không có token"
        });
    }

    const token = authHeader.split(" ")[1];

    try {
        const decoded = jwt.verify(token, process.env.JWT_SECRET);

        res.json({
            message: "Token hợp lệ",
            user: decoded
        });
    } catch (error) {
        res.status(401).json({
            message: "Token không hợp lệ hoặc đã hết hạn"
        });
    }
});

module.exports = router;