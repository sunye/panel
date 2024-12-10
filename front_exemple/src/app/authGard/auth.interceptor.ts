import { HttpEvent, HttpHandler, HttpHandlerFn, HttpInterceptor, HttpInterceptorFn, HttpRequest } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";


@Injectable()
export class AuthInterceptor implements HttpInterceptor {
    intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {

        const token = localStorage.getItem('token');

        if (token) {
            req = req.clone({
                setHeaders: {
                    Authorization: `Bearer ${token}`
                }
            });
        } 
        return next.handle(req);
    }
}

export const authenticationInterceptor: HttpInterceptorFn = (req: HttpRequest<unknown>, next:
    HttpHandlerFn) => {
        let modifiedReq = req;
       if(localStorage.getItem('tokenAuth')){
        const userToken = localStorage.getItem('tokenAuth'); 
        modifiedReq = req.clone({
        setHeaders: {
            Authorization: `Bearer ${userToken}`
        }
       });
       }
    
       return next(modifiedReq);
    };