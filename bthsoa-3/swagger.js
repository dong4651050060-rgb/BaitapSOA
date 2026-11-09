module.exports = {
    openapi: "3.0.0",
    info: {
        title: "Auth Service (Bài thực hành số 2)",
        version: "1.0.0",
        description: "Đăng nhập, cấp JWT và xác thực token"
    },
    components: {
        securitySchemes: {
            bearerAuth: { type: "http", scheme: "bearer", bearerFormat: "JWT" }
        }
    },
    paths: {
        "/login": {
            post: {
                tags: ["Auth"],
                summary: "Đăng nhập và nhận token",
                requestBody: {
                    required: true,
                    content: {
                        "application/json": {
                            schema: {
                                type: "object",
                                required: ["userName", "password"],
                                properties: {
                                    userName: { type: "string", example: "admin" },
                                    password: { type: "string", example: "123456" }
                                }
                            }
                        }
                    }
                },
                responses: {
                    200: { description: "Đăng nhập thành công, trả về token" },
                    401: { description: "Sai username hoặc password" }
                }
            }
        },
        "/auth": {
            post: {
                tags: ["Auth"],
                summary: "Kiểm tra token có hợp lệ không",
                security: [{ bearerAuth: [] }],
                responses: {
                    200: { description: "Token hợp lệ" },
                    401: { description: "Không có token, token sai hoặc đã hết hạn" }
                }
            }
        },
        "/hello": {
            get: {
                tags: ["Hello"],
                summary: "Hello World (phải có token)",
                security: [{ bearerAuth: [] }],
                responses: {
                    200: { description: "Hello World" },
                    401: { description: "Không có token, token sai hoặc đã hết hạn" }
                }
            }
        }
    }
};