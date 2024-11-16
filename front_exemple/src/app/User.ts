export class User {
    private _id: string | undefined;
    private _username: string | undefined;
    private _token: string | undefined;
    private _password: string | undefined;

    get token(): string | undefined {
        return this._token; // Retourne la propriété privée directement
    }

    set token(token: string) {
        this._token = token; // Affecte à la propriété privée
    }

    get username(): string | undefined {
        return this._username; // Retourne la propriété privée directement
    }

    set username(username: string) {
        this._username = username; // Affecte à la propriété privée
    }

    get id(): string | undefined {
        return this._id; // Retourne la propriété privée directement
    }

    set id(id: string) {
        this._id = id; // Affecte à la propriété privée
    }

    get password(): string | undefined {
        return this._password; // Retourne la propriété privée directement
    }

    set password(password: string) {
        this._password = password; // Affecte à la propriété privée
    }
}
