export class User {
    private _id : string | undefined;
    private _username : string | undefined; 
    private _token : string | undefined;
    private _password : string | undefined;

    get token() : string | undefined {
        return this.token;
    }

    set token(token : string) {
        this.token = token;
    }
    get username() : string | undefined {
        return this.username;
    }

    set username(username : string) {
        this.username = username;
    }

    get id() : string | undefined {
        return this.id;
    }

    set id(id : string) {
        this.id = id;
    }

    get password() : string | undefined {
        return this.password;
    }

    set password(password : string) {
        this.password = password;
    }
}