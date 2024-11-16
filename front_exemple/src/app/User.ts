export class User {
    private _id: string | undefined;
    private _username: string | undefined;
    private _token: string | undefined;
    private _password: string | undefined;

    get token(): string | undefined {
        return this._token;
    }

    set token(token: string) {
        this._token = token;
    }

    get username(): string | undefined {
        return this._username;
    }

    set username(username: string) {
        this._username = username;
    }

    get id(): string | undefined {
        return this._id;
    }

    set id(id: string) {
        this._id = id;
    }

    get password(): string | undefined {
        return this._password;
    }

    set password(password: string) {
        this._password = password;
    }
}
