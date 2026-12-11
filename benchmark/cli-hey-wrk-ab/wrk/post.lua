-- wrk POST script: sends a form-urlencoded create-listing request
wrk.method = "POST"
wrk.headers["Content-Type"] = "application/x-www-form-urlencoded"
wrk.body = "user_id=1&listing_type=rent&price=5000"
